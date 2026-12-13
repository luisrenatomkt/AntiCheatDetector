package com.anticheatdetector.detectors.network;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Silêncio seguido de salto de posição com a própria conexão saudável. Evidência fraca. */
public final class BlinkDetector extends AbstractDetector {
    public BlinkDetector() { super(DetectorType.BLINK); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        PlayerSample s = p.latest(), prev = p.samples.get(1);
        if (prev == null) return;
        if (!s.moved) { st.streak++; return; }
        double jump = Math.hypot(s.x - prev.x, s.z - prev.z);
        boolean blink = st.streak >= 20 && jump > 3.5 && ctx.networkQuality > 0.85 && !p.movementExempt(ctx.tick);
        st.streak = 0;
        if (blink && tally(p.id, true, 4, 2))
            ctx.emit(p, type(), 0.5, 0.35, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Pausas seguidas de saltos de posição", String.format("%.1f blocos", jump));
    }
}
