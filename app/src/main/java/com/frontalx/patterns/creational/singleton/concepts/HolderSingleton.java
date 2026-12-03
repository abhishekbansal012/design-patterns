package com.frontalx.patterns.creational.singleton.concepts;

// Initialization-on-demand holder idiom: lazy and thread-safe with no volatile or synchronized.
// It relies on the JVM initializing each class once, under a lock, on first use.
public class HolderSingleton {

    static {
        System.out.println("  [JVM] HolderSingleton class initialized");
    }

    private HolderSingleton() {
        System.out.println("  [JVM] HolderSingleton constructor runs");
    }

    // The JVM initializes Holder only when getInstance() first reads Holder.INSTANCE
    private static class Holder {
        static {
            System.out.println("  [JVM] Holder class initialized");
        }

        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }

    // Doesn't read Holder.INSTANCE, so calling it initializes HolderSingleton but not Holder
    public static void printDescription() {
        System.out.println("  HolderSingleton: lazy, thread-safe, no locks in our code");
    }
}
