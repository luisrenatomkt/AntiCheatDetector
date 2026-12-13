package com.anticheatdetector.detectors.clicking;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** NOT_OBSERVABLE: não há dados no cliente; nunca gera evidência. O motivo está em DetectorType. */
public final class AutoClickerUnobservable extends AbstractDetector {
    public AutoClickerUnobservable(DetectorType type) { super(type); }
    @Override public boolean hasEnoughData(java.util.UUID id) { return false; }
}
