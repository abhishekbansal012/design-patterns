package com.frontalx.patterns.creational.singleton.concepts;

// Broken on purpose: `running` is not volatile, so the polling thread may never see stop().
// Compare with VolatileOrderPoller, which differs only in the volatile keyword.
public class NonVolatileOrderPoller implements Runnable {

    private boolean running = true;
    private long polls;

    @Override
    public void run() {
        // The JIT may read `running` once and reuse the cached value forever
        while (running) {
            polls++; // simulates checking the order queue; no I/O or locks, which would hide the bug
        }
        System.out.println("  Poller saw the stop signal after " + polls + " polls");
    }

    public void stop() {
        running = false;
    }
}
