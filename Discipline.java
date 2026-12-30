package com.arcanescience;

/** The four great systems, plus perception and non-systematic magic. */
public enum Discipline {
    ACCELERATION_WEIGHT,
    MOVEMENT_OSCILLATION,
    CONVERGENCE_DISPERSION,
    ABSORPTION_RELEASE,
    PERCEPTION,
    NON_SYSTEMATIC;

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public String translationKey() {
        return "discipline." + ArcaneScience.MODID + "." + id();
    }
}
