package com.anticheatdetector.detectors.movement;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** Deslocamento horizontal líquido por segundo, sustentado por várias janelas. */
public final class SpeedDetector extends AbstractDetector {
    public SpeedDetector() { super(DetectorType.SPEED); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        PlayerSample now = p.latest(), old = p.samples.get(20);
        if (old == null || p.movementExempt(ctx.tick)) { st.streak = 0; return; }
        double bps = Math.hypot(now.x - old.x, now.z - old.z) * 20.0 / (now.tick - old.tick);
        double limit = 9.0;
        for (int i = 0; i <= 20; i++) {
            PlayerSample s = p.samples.get(i);
            if (s.iceBelow) limit = Math.max(limit, 13);
            if (s.potion) limit = Math.max(limit, 13);
        }
        st.streak = bps > limit ? st.streak + 1 : 0;
        if (st.streak >= 20 && cooldown(p.id, ctx.tick, 60))
            ctx.emit(p, type(), (bps - limit) / 5 + 0.4, 0.75, "move:" + p.id + ':' + (ctx.tick / 40),
                    "Velocidade horizontal acima do esperado", String.format("%.1f b/s (limite %.1f)", bps, limit));
    }
}
