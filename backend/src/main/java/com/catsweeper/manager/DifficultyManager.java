package com.catsweeper.manager;

import com.catsweeper.model.Difficulty;
import org.springframework.stereotype.Component;

/** Resolves difficulty names from frontend strings. */
@Component
public class DifficultyManager {
    public Difficulty resolve(String name) {
        if (name == null) return Difficulty.HOUSE_CAT;
        try { return Difficulty.valueOf(name.toUpperCase()); }
        catch (IllegalArgumentException e) { return Difficulty.HOUSE_CAT; }
    }
}
