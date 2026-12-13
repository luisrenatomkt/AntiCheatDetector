package com.anticheatdetector.config;

import com.anticheatdetector.analysis.DetectorType;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Modelo serializado em config/anticheatdetector.json. */
public final class Config {
    public General general = new General();
    public Map<String, Group> categories = new LinkedHashMap<String, Group>();
    public Set<DetectorType> disabledDetectors = EnumSet.noneOf(DetectorType.class);
    public Rendering rendering = new Rendering();
    public Hud hud = new Hud();
    public Notifications notifications = new Notifications();

    public static final class General {
        public boolean enabled = true, inspector = true;
        public int suspectScore = 20, highScore = 50, veryHighScore = 80;
        public int observationDistance = 48, analysisIntervalTicks = 1, minObservationSeconds = 10;
        public double halfLifeSeconds = 90;
    }

    /** Uma por categoria: combat, movement, rotation, building, network, visual, misc. */
    public static final class Group {
        public boolean enabled = true;
        public double sensitivity = 1.0;
    }

    public static final class Rendering {
        public boolean indicators = true, throughWalls = false, showLegit = true;
        public float scale = 1.0f;
        public int maxDistance = 32;
    }

    public static final class Hud {
        public boolean enabled = true, counts = true, topSuspect = true, status = true;
        public int x = 4, y = 4;
        public float scale = 1.0f;
    }

    public static final class Notifications {
        public boolean enabled = true, sound = true;
        public int minScore = 50, cooldownSeconds = 20;
        public Set<DetectorType.Category> categories = EnumSet.allOf(DetectorType.Category.class);
    }

    public Group group(DetectorType.Category c) {
        Group g = categories.get(c.name().toLowerCase(java.util.Locale.ROOT));
        return g == null ? new Group() : g;
    }

    public boolean isEnabled(DetectorType t) {
        return group(t.category).enabled && !disabledDetectors.contains(t);
    }

    /** Preenche campos ausentes ou inválidos após carregar o JSON. */
    public Config sanitize() {
        if (general == null) general = new General();
        if (categories == null) categories = new LinkedHashMap<String, Group>();
        if (disabledDetectors == null) disabledDetectors = EnumSet.noneOf(DetectorType.class);
        if (rendering == null) rendering = new Rendering();
        if (hud == null) hud = new Hud();
        if (notifications == null) notifications = new Notifications();
        if (notifications.categories == null) notifications.categories = EnumSet.allOf(DetectorType.Category.class);
        disabledDetectors.remove(null);
        notifications.categories.remove(null);
        for (DetectorType.Category c : DetectorType.Category.values()) {
            String k = c.name().toLowerCase(java.util.Locale.ROOT);
            if (categories.get(k) == null) categories.put(k, new Group());
            Group g = categories.get(k);
            g.sensitivity = Math.max(0.25, Math.min(1.5, g.sensitivity));
        }
        general.analysisIntervalTicks = Math.max(1, Math.min(4, general.analysisIntervalTicks));
        general.halfLifeSeconds = Math.max(10, general.halfLifeSeconds);
        return this;
    }
}
