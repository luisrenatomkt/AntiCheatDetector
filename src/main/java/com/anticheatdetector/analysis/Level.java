package com.anticheatdetector.analysis;

public enum Level {
    INCONCLUSIVE("INCONCLUSIVE", 0xAAAAAA), LEGIT("LEGIT", 0x55FF55), SUSPECT("SUSPECT", 0xFFFF55),
    HIGH("HIGH SUSPECT", 0xFFAA00), VERY_HIGH("VERY HIGH SUSPECT", 0xFF5555);

    public final String label;
    public final int color;

    Level(String label, int color) { this.label = label; this.color = color; }
}
