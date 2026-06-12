package com.moodtunes.service;

import com.moodtunes.dto.MoodResult;
import com.moodtunes.model.Mood;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SentimentAnalyzerTest {

    private final SentimentAnalyzer analyzer = new SentimentAnalyzer();

    @Test
    void detectsJoyForUpbeatPositiveText() {
        MoodResult r = analyzer.analyze(
                "Today was amazing! I felt so excited and happy, we danced and celebrated all night.");
        assertEquals(Mood.JOYFUL.name(), r.mood());
        assertTrue(r.valence() > 0, "valence should be positive");
    }

    @Test
    void detectsSadnessForLowNegativeText() {
        MoodResult r = analyzer.analyze(
                "I feel so lonely and empty tonight. I cried and everything just feels heavy and broken.");
        assertEquals(Mood.SAD.name(), r.mood());
        assertTrue(r.valence() < 0, "valence should be negative");
    }

    @Test
    void detectsCalmForPeacefulText() {
        MoodResult r = analyzer.analyze(
                "A quiet, peaceful morning. I felt calm and relaxed, content with a gentle cup of tea.");
        assertEquals(Mood.CALM.name(), r.mood());
    }

    @Test
    void handlesNegation() {
        MoodResult positive = analyzer.analyze("I am happy.");
        MoodResult negated = analyzer.analyze("I am not happy.");
        assertTrue(negated.valence() < positive.valence(),
                "negated 'not happy' should score lower than 'happy'");
    }

    @Test
    void emptyTextIsNeutral() {
        MoodResult r = analyzer.analyze("");
        assertEquals(Mood.NEUTRAL.name(), r.mood());
        assertEquals(0.0, r.confidence());
    }
}
