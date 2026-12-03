package com.frontalx.patterns.creational.singleton.concepts;

import java.util.concurrent.atomic.AtomicInteger;

public class OrderCounter {

    // volatile makes the latest value visible, but ++ is still three steps: read, add, write
    private volatile int volatileCount;

    // AtomicInteger does the read-add-write as one indivisible step
    private final AtomicInteger atomicCount = new AtomicInteger();

    public void recordWithVolatile() {
        volatileCount++; // two threads can read the same value and both write value + 1
    }

    public void recordWithAtomic() {
        atomicCount.incrementAndGet();
    }

    public int getVolatileCount() {
        return volatileCount;
    }

    public int getAtomicCount() {
        return atomicCount.get();
    }
}
