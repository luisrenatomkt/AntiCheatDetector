package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Golpes em que a linha de visão não toca a hitbox em nenhuma posição recente. */
public final class HitboxDetector extends AbstractDetector {
    public HitboxDetector() { super(DetectorType.HITBOX); }
    @Override protected int minObservations() { return 8; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        if (Math.abs(Geometry.yawError(a.latest(), v.latest())) > 70) return; // já tratado por KillAura
        boolean hit = false;
        for (int i = 0; i < 5 && i < a.samples.size() && !hit; i++)
            for (int j = 0; j < 8 && j < v.samples.size() && !hit; j++)
                hit = Geometry.rayHits(a.samples.get(i), v.samples.get(j), 0.25);
        if (tally(a.id, !hit, 12, 6))
            ctx.emit(a, type(), 0.6, 0.55, "hit:" + a.id + ':' + ctx.tick,
                    "Golpes com a mira fora da hitbox", "6 de 12 golpes");
    }
}
