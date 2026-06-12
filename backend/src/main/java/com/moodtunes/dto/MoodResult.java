package com.moodtunes.dto;

import java.util.List;

/**
 * The outcome of sentiment analysis on a journal entry.
 *
 * @param mood          machine-readable mood key (enum name, e.g. "JOYFUL")
 * @param label         human-readable mood label
 * @param description   short description of the mood
 * @param emoji         emoji representing the mood
 * @param color         hex accent color for the UI
 * @param valence       positivity score, -1.0 (negative) .. 1.0 (positive)
 * @param energy        energy score, 0.0 (calm) .. 1.0 (intense)
 * @param confidence    how strongly the text signalled this mood, 0.0 .. 1.0
 * @param keywords      notable sentiment-bearing words detected in the entry
 */
public record MoodResult(
        String mood,
        String label,
        String description,
        String emoji,
        String color,
        double valence,
        double energy,
        double confidence,
        List<String> keywords
) {
}
