package com.frontalx.patterns.creational.singleton.concepts;

// Same as NonVolatileOrderPoller, except `running` is volatile
public class VolatileOrderPoller implements Runnable {

    // volatile: every read sees the latest write from any thread
    private volatile boolean running = true;
    private long polls;

    @Override
    public void run() {
        while (running) {
            polls++; // simulates checking the order queue
        }
        System.out.println("  Poller saw the stop signal after " + polls + " polls");
    }

    public void stop() {
        running = false;
    }
}
