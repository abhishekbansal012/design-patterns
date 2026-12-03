package com.frontalx.patterns.creational.singleton.concepts;

import com.frontalx.patterns.creational.singleton.threadsafesingleton.Singleton;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

public class ClassLoaderDemo {

    public static void main(String[] args) throws Exception {
        System.out.println("1. Which loader loaded which class");
        showHierarchy();
        System.out.println();

        System.out.println("2. Classes are initialized lazily, once, under a JVM lock");
        showLazyInitialization();
        System.out.println();

        System.out.println("3. Two class loaders give two singletons");
        showTwoLoaders();
    }

    private static void showHierarchy() {
        System.out.println("  java.lang.String     -> " + nameOf(String.class.getClassLoader()));
        System.out.println("  java.sql.Connection  -> " + nameOf(java.sql.Connection.class.getClassLoader()));
        System.out.println("  Singleton (our code) -> " + nameOf(Singleton.class.getClassLoader()));

        // Each loader asks its parent first, so walk up the chain
        System.out.print("  Parent chain:          ");
        ClassLoader loader = Singleton.class.getClassLoader();
        while (loader != null) {
            System.out.print(nameOf(loader) + " -> ");
            loader = loader.getParent();
        }
        System.out.println(nameOf(null));
    }

    private static void showLazyInitialization() throws InterruptedException {
        System.out.println("  Calling a static method that doesn't touch Holder:");
        HolderSingleton.printDescription();

        System.out.println("  Four threads call getInstance() at the same time:");
        HolderSingleton[] results = new HolderSingleton[4];
        Thread[] threads = new Thread[results.length];
        for (int i = 0; i < threads.length; i++) {
            int index = i;
            threads[i] = new Thread(() -> results[index] = HolderSingleton.getInstance());
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        boolean allSame = true;
        for (HolderSingleton result : results) {
            allSame &= result == results[0];
        }
        System.out.println("  All four threads got the same instance: " + allSame);
    }

    private static void showTwoLoaders() throws Exception {
        // Where our compiled classes live (a directory or a JAR)
        URL classes = Singleton.class.getProtectionDomain().getCodeSource().getLocation();

        // The parent is the platform loader, not the app loader, so these loaders can't delegate
        // to the app loader and must load Singleton themselves, like two web apps in Tomcat
        ClassLoader platform = ClassLoader.getPlatformClassLoader();
        try (URLClassLoader pluginA = new URLClassLoader("plugin-A", new URL[] {classes}, platform);
             URLClassLoader pluginB = new URLClassLoader("plugin-B", new URL[] {classes}, platform)) {

            Object fromA = getInstanceVia(pluginA, "FOO");
            Object fromB = getInstanceVia(pluginB, "BAR");
            Singleton fromApp = Singleton.getInstance("BAZ");

            System.out.println("  plugin-A instance value: " + valueOf(fromA));
            System.out.println("  plugin-B instance value: " + valueOf(fromB));
            System.out.println("  app      instance value: " + fromApp.value);
            System.out.println("  Same class name? " + fromA.getClass().getName().equals(fromB.getClass().getName()));
            System.out.println("  Same class?      " + (fromA.getClass() == fromB.getClass()));

            // The JVM identifies a class by name + loader, so this cast fails
            try {
                Singleton cast = (Singleton) fromA;
                System.out.println("  Cast worked: " + cast.value);
            } catch (ClassCastException e) {
                System.out.println("  Casting plugin-A's instance to the app's Singleton throws ClassCastException:");
                System.out.println("    " + e.getMessage());
            }
        }
    }

    // Loads Singleton through the given loader and calls getInstance(value) by reflection,
    // because the compiler only knows about the app loader's Singleton class
    private static Object getInstanceVia(ClassLoader loader, String value) throws Exception {
        Class<?> singletonClass = loader.loadClass(Singleton.class.getName());
        Method getInstance = singletonClass.getMethod("getInstance", String.class);
        return getInstance.invoke(null, value);
    }

    private static Object valueOf(Object singleton) throws Exception {
        return singleton.getClass().getField("value").get(singleton);
    }

    private static String nameOf(ClassLoader loader) {
        return loader == null ? "bootstrap" : loader.getName();
    }
}
