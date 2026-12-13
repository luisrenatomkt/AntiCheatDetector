package com.anticheatdetector.detectors.building;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Taxa de colocação acima do que segurar ou clicar rapidamente produz. */
public final class FastPlaceDetector extends AbstractDetector {
    public FastPlaceDetector() { super(DetectorType.FASTPLACE); }
    @Override protected int minObservations() { return 10; }

    @Override public void onPlacement(DetectionContext ctx, PlayerHistory p, int[] block) {
        State s = state(p.id);
        s.observations++;
        if (ctx.tick - s.mark > 20) { s.mark = ctx.tick; s.streak = 0; }
        if (++s.streak > 14 && ctx.networkQuality > 0.8 && cooldown(p.id, ctx.tick, 100))
            ctx.emit(p, type(), 0.7, 0.55, "build:" + p.id + ':' + (ctx.tick / 40),
                    "Colocação de blocos muito rápida", s.streak + " blocos em até 1 s");
    }
}
