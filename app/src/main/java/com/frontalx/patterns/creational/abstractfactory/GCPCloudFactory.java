package com.frontalx.patterns.creational.abstractfactory;

public class GCPCloudFactory implements CloudResourceFactory {
    @Override
    public Storage createStorage() {
        return new GoogleCloudStorage();
    }

    @Override
    public Compute createCompute() {
        return new GoogleComputeEngine();
    }
}