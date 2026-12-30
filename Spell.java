package com.arcanescience;

/**
 * cost = psions spent, activationTicks = how long the activation sequence takes to load,
 * cooldownTicks = pause before the next cast.
 */
public enum Spell {
    SELF_ACCELERATION(Discipline.ACCELERATION_WEIGHT, 15, 6, 20),
    WEIGHT_REDUCTION(Discipline.ACCELERATION_WEIGHT, 20, 14, 40),
    GRAVITY_PRESS(Discipline.ACCELERATION_WEIGHT, 30, 24, 60),

    REPULSION(Discipline.MOVEMENT_OSCILLATION, 25, 16, 40),
    FLASH_FREEZE(Discipline.MOVEMENT_OSCILLATION, 20, 18, 30),
    THERMAL_OSCILLATION(Discipline.MOVEMENT_OSCILLATION, 20, 18, 30),

    CONVERGENCE(Discipline.CONVERGENCE_DISPERSION, 20, 20, 40),
    DISPERSAL(Discipline.CONVERGENCE_DISPERSION, 15, 16, 20),

    TRANSMUTATION(Discipline.ABSORPTION_RELEASE, 20, 30, 20),
    CATALYSIS(Discipline.ABSORPTION_RELEASE, 15, 20, 20),
    DISCHARGE(Discipline.ABSORPTION_RELEASE, 30, 20, 40),

    INFORMATION_SIGHT(Discipline.PERCEPTION, 25, 20, 100),

    PSION_BULLET(Discipline.NON_SYSTEMATIC, 20, 4, 30);

    public final Discipline discipline;
    public final int cost;
    public final int activationTicks;
    public final int cooldownTicks;

    Spell(Discipline discipline, int cost, int activationTicks, int cooldownTicks) {
        this.discipline = discipline;
        this.cost = cost;
        this.activationTicks = activationTicks;
        this.cooldownTicks = cooldownTicks;
    }

    public String translationKey() {
        return "spell." + ArcaneScience.MODID + "." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
