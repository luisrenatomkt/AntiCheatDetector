package com.anticheatdetector.detectors.rotation;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

public final class InvalidRotationDetector extends AbstractDetector {
    public InvalidRotationDetector() { super(DetectorType.INVALID_ROTATION); }

    @Override public void onSample(DetectionContext ctx, PlayerHistory p) {
        State st = state(p.id);
        st.observations++;
        float pitch = p.latest().pitch;
        if (Math.abs(pitch) > 92 && cooldown(p.id, ctx.tick, 100))
            ctx.emit(p, type(), 1, 0.9, "pitch:" + p.id + ':' + ctx.tick,
                    "Pitch impossível em um cliente normal", "pitch " + Math.round(pitch));
    }
}
