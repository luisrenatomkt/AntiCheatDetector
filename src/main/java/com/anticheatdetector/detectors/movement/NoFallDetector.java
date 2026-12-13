package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Declara onGround durante uma queda sem nenhum bloco abaixo. */
public final class NoFallDetector extends AbstractDetector {
    public NoFallDetector() { super(DetectorType.NOFALL); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample s = p.latest(), old = p.samples.get(4);
        if (old == null || !s.moved || p.movementExempt(ctx.tick)) return;
        boolean falling = old.y - s.y > 1.2 && !s.groundBelow && !old.groundBelow && !s.inLiquid && !s.onLadder;
        if (falling && tally(p.id, s.onGround, 8, 3))
            ctx.emit(p, type(), 0.75, 0.7, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Informa estar no chão durante queda", String.format("caiu %.1f em 200 ms", old.y - s.y));
    }
}
