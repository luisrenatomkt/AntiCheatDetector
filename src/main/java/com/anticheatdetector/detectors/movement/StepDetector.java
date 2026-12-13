package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Sobe um bloco inteiro de uma vez, sem arco de pulo. */
public final class StepDetector extends AbstractDetector {
    public StepDetector() { super(DetectorType.STEP); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        state(p.id).observations++;
        PlayerSample s = p.latest(), prev = p.samples.get(1);
        if (prev == null || !s.moved || p.movementExempt(ctx.tick) || ctx.networkQuality < 0.7) return;
        double rise = s.y - prev.y;
        boolean step = rise > 0.9 && rise < 2.1 && s.onGround && prev.onGround && s.groundBelow
                && prev.groundBelow && !s.onLadder && !s.inLiquid && !s.bouncyBelow;
        if (step && tally(p.id, true, 4, 3))
            ctx.emit(p, type(), 0.65, 0.6, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Subidas instantâneas de um bloco", String.format("%.2f em 50 ms", rise));
    }
}
