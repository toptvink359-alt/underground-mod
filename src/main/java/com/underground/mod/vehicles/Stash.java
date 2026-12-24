package com.underground.mod.vehicles;

/** Тайники машины как диапазоны общего инвентаря. */
public enum Stash {
    TRUNK("trunk", 0, 27),
    SEAT_LEFT("seat_left", 27, 5),
    SEAT_RIGHT("seat_right", 32, 5),
    WHEEL_FL("wheel_fl", 37, 1),
    WHEEL_FR("wheel_fr", 38, 1),
    WHEEL_BL("wheel_bl", 39, 1),
    WHEEL_BR("wheel_br", 40, 1),
    HOOD("hood", 41, 9);

    public static final int TOTAL = 50;

    public final String id;
    public final int start;
    public final int size;

    Stash(String id, int start, int size) {
        this.id = id;
        this.start = start;
        this.size = size;
    }
}
