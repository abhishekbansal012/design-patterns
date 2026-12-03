package com.frontalx.patterns.creational.abstractfactory;

public class GoogleComputeEngine implements Compute {
    @Override
    public void runInstance() {
        System.out.println("Running a Google Compute Engine instance");
    }
}
