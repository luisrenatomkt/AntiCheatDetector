package com.anticheatdetector.detectors.miscellaneous;

import com.anticheatdetector.analysis.*;
import com.anticheatdetector.detectors.*;
import com.anticheatdetector.tracking.*;

/** NOT_OBSERVABLE: não há dados no cliente; nunca gera evidência. O motivo está em DetectorType. */
public final class MiscUnobservable extends AbstractDetector {
    public MiscUnobservable(DetectorType type) { super(type); }
    @Override public boolean hasEnoughData(java.util.UUID id) { return false; }
}
