package com.anticheatdetector.detectors.combat;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Crítico aplicado por quem permaneceu no chão: fisicamente impossível no vanilla. */
public final class CriticalsDetector extends AbstractDetector {
    public CriticalsDetector() { super(DetectorType.CRITICALS); }
    @Override protected int minObservations() { return 3; }

    @Override public void onHit(DetectionContext ctx, PlayerHistory a, PlayerHistory v, boolean critical) {
        if (!critical || a.samples.size() < 8 || a.movementExempt(ctx.tick)) return;
        double y = a.latest().y;
        boolean flat = true;
        for (int i = 0; i < 8; i++) {
            PlayerSample s = a.samples.get(i);
            flat &= s.groundBelow && !s.inLiquid && !s.onLadder && Math.abs(s.y - y) < 0.04;
        }
        if (tally(a.id, flat, 6, 3))
            ctx.emit(a, type(), 0.8, 0.7, "crit:" + a.id + ':' + ctx.tick,
                    "Golpes críticos sem sair do chão", "altura constante por 400 ms");
    }
}
