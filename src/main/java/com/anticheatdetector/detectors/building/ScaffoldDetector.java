package com.anticheatdetector.detectors.building;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Ponte rápida colocando blocos sob os pés sem olhar para baixo. */
public final class ScaffoldDetector extends AbstractDetector {
    public ScaffoldDetector() { super(DetectorType.SCAFFOLD); }
    @Override protected int minObservations() { return 5; }

    @Override public void onPlacement(DetectionContext ctx, PlayerHistory p, int[] block) {
        PlayerSample s = p.latest(), old = p.samples.get(10);
        if (old == null || p.movementExempt(ctx.tick)) return;
        double speed = Math.hypot(s.x - old.x, s.z - old.z) * 2;
        if (tally(p.id, speed > 3 && s.pitch < 45 && !s.sneaking, 10, 5))
            ctx.emit(p, type(), 0.8, 0.65, "build:" + p.id + ':' + (ctx.tick / 40),
                    "Constrói sob os pés em movimento sem olhar para baixo",
                    String.format("%.1f b/s, pitch %.0f", speed, s.pitch));
    }
}
