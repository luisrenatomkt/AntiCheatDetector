package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Inversão de queda para subida sem apoio. */
public final class AirJumpDetector extends AbstractDetector {
    public AirJumpDetector() { super(DetectorType.AIRJUMP); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample a = p.samples.get(8), b = p.samples.get(4), c = p.latest();
        if (a == null || p.movementExempt(ctx.tick)) return;
        for (int i = 0; i <= 8; i++) {
            PlayerSample s = p.samples.get(i);
            if (s.groundBelow || s.inLiquid || s.liquidBelow || s.onLadder || s.inWeb || s.bouncyBelow) return;
        }
        if (a.y - b.y > 0.3 && c.y - b.y > 0.5 && cooldown(p.id, ctx.tick, 20) && tally(p.id, true, 3, 2))
            ctx.emit(p, type(), 0.8, 0.7, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Novo salto em pleno ar", String.format("subiu %.2f após cair", c.y - b.y));
    }
}
