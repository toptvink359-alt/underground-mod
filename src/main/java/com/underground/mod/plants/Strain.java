package com.underground.mod.plants;

/** Разновидности ганджубасика: шанс роста (1 из N), базовый урожай, бонус качества. */
public enum Strain {
    EMERALD("emerald", 4, 2, 0),
    NIGHT("night", 7, 1, 20),
    SUN("sun", 5, 3, -10);

    public final String id;
    public final int growthChance;
    public final int baseYield;
    public final int qualityBonus;

    Strain(String id, int growthChance, int baseYield, int qualityBonus) {
        this.id = id;
        this.growthChance = growthChance;
        this.baseYield = baseYield;
        this.qualityBonus = qualityBonus;
    }
}
