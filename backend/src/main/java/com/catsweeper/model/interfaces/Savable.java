package com.catsweeper.model.interfaces;

import java.util.Map;

/**
 * Abstraction: anything that can produce/consume a portable snapshot.
 * Used by {@code SaveManager} so it doesn't need to know concrete types —
 * this is classic interface-based polymorphism.
 */
public interface Savable {
    /** Serialize current state to a map (JSON-friendly). */
    Map<String, Object> toSnapshot();

    /** Restore state from a previously produced snapshot. */
    void fromSnapshot(Map<String, Object> snapshot);
}
