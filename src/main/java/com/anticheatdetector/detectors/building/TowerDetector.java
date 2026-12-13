package com.anticheatdetector.detectors.building;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Torre subindo mais rápido que pulo + colocação permitem (~3 b/s). */
public final class TowerDetector extends AbstractDetector {
    public TowerDetector() { super(DetectorType.TOWER); }
    @Override protected int minObservations() { return 5; }

    @Override public void onPlacement(DetectionContext ctx, PlayerHistory p, int[] block) {
        PlayerSample s = p.latest(), old = p.samples.get(20);
        if (old == null || p.movementExempt(ctx.tick) || s.potion) return;
        double rise = s.y - old.y;
        if (tally(p.id, rise > 5 && Math.hypot(s.x - old.x, s.z - old.z) < 1.5, 8, 4))
            ctx.emit(p, type(), 0.8, 0.65, "build:" + p.id + ':' + (ctx.tick / 40),
                    "Torre rápida demais", String.format("%.1f blocos em 1 s", rise));
    }
}
