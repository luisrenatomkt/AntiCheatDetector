package com.anticheatdetector.tracking;

import com.anticheatdetector.config.Config;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Tudo o que a thread principal observou em um tick. */
public final class TickFrame {
    public long tick;
    public UUID localId;
    public Config config;
    /** 0..1: qualidade estimada da rede. */
    public double networkQuality = 1;
    public boolean stalled;
    public final List<PlayerSample> players = new ArrayList<PlayerSample>();
    public final List<UUID> swings = new ArrayList<UUID>();
    public final List<UUID> hurts = new ArrayList<UUID>();
    /** Vítimas que receberam a animação de golpe crítico. */
    public final List<UUID> crits = new ArrayList<UUID>();
    /** Blocos sólidos que surgiram: {x, y, z}. */
    public final List<int[]> placements = new ArrayList<int[]>();
}
