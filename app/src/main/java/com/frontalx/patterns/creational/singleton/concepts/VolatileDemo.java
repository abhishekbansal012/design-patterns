package com.frontalx.patterns.creational.singleton.concepts;

public class VolatileDemo {

    private static final int ORDERS_PER_THREAD = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("1. Visibility without volatile");
        NonVolatileOrderPoller plainPoller = new NonVolatileOrderPoller();
        if (startThenStop(plainPoller, plainPoller::stop)) {
            System.out.println("  It stopped this time, but nothing guarantees that. Run the demo again.");
        } else {
            System.out.println("  Still running 1 second after stop(). It never saw running = false.");
        }
        System.out.println();

        System.out.println("2. Visibility with volatile");
        VolatileOrderPoller volatilePoller = new VolatileOrderPoller();
        startThenStop(volatilePoller, volatilePoller::stop);
        System.out.println();

        System.out.println("3. volatile does not make ++ atomic");
        countOrders();
    }

    // Starts the poller, asks it to stop after 500 ms, and reports whether it stopped within 1 second
    private static boolean startThenStop(Runnable poller, Runnable stop) throws InterruptedException {
        Thread thread = new Thread(poller, "order-poller");
        thread.setDaemon(true); // a stuck poller must not keep the JVM alive
        thread.start();

        Thread.sleep(500);
        stop.run();
        thread.join(1000);
        return !thread.isAlive();
    }

    private static void countOrders() throws InterruptedException {
        OrderCounter counter = new OrderCounter();

        runOnTwoThreads(counter::recordWithVolatile);
        runOnTwoThreads(counter::recordWithAtomic);

        int expected = 2 * ORDERS_PER_THREAD;
        int lost = expected - counter.getVolatileCount();
        System.out.println("  Expected:       " + expected);
        System.out.println("  volatile int:   " + counter.getVolatileCount() + " (lost " + lost + " updates)");
        System.out.println("  AtomicInteger:  " + counter.getAtomicCount());
    }

    // Two checkout threads record orders at the same time
    private static void runOnTwoThreads(Runnable recordOrder) throws InterruptedException {
        Runnable checkout = () -> {
            for (int i = 0; i < ORDERS_PER_THREAD; i++) {
                recordOrder.run();
            }
        };
        Thread first = new Thread(checkout, "checkout-1");
        Thread second = new Thread(checkout, "checkout-2");
        first.start();
        second.start();
        first.join();
        second.join();
    }
}
