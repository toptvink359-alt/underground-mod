package com.underground.mod.machines;

public enum MachineType {
    TABLE("table"),
    LAB("lab"),
    PURIFIER("purifier");

    public final String id;

    MachineType(String id) {
        this.id = id;
    }
}
