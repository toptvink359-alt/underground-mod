package com.underground.mod.items;

/** Вымышленные игровые вещества. */
public enum Substance {
    EMERALD("roll_emerald"),
    NIGHT("roll_night"),
    SUN("roll_sun"),
    CRYSTAL("crystal"),
    DUST("pure_dust");

    public final String id;

    Substance(String id) {
        this.id = id;
    }
}
