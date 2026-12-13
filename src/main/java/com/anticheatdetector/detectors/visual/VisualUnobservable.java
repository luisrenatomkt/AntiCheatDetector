package com.anticheatdetector.detectors.visual;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** NOT_OBSERVABLE: não há dados no cliente; nunca gera evidência. O motivo está em DetectorType. */
public final class VisualUnobservable extends AbstractDetector {
    public VisualUnobservable(DetectorType type) { super(type); }
    @Override public boolean hasEnoughData(java.util.UUID id) { return false; }
}
