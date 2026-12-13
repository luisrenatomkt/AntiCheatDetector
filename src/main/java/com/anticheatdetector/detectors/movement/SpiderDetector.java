package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Sobe parede sem escada: ganho de altura maior que um pulo, encostado. */
public final class SpiderDetector extends AbstractDetector {
    public SpiderDetector() { super(DetectorType.SPIDER); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample old = p.samples.get(16);
        if (old == null || p.movementExempt(ctx.tick)) return;
        for (int i = 0; i <= 16; i++) {
            PlayerSample s = p.samples.get(i);
            if (!s.wallAdjacent || s.onLadder || s.inLiquid || s.inWeb || s.bouncyBelow) return;
            if (i < 16 && s.y < p.samples.get(i + 1).y - 0.01) return;
        }
        double rise = p.latest().y - old.y;
        if (rise > 1.8 && !p.latest().groundBelow && cooldown(p.id, ctx.tick, 60))
            ctx.emit(p, type(), 0.8, 0.7, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Escalada de parede sem escada", String.format("subiu %.1f blocos", rise));
    }
}
