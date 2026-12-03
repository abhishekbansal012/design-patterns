package com.frontalx.patterns.creational.prototype.serializationapproach;

import java.io.Serializable;

public interface Prototype extends Serializable {
    Prototype deepClone();
}
