package com.frontalx.patterns.creational.abstractfactory;

public interface CloudResourceFactory {

    Storage createStorage();
    Compute createCompute();

}
