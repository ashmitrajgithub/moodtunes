package com.moodtunes.service;

import com.moodtunes.dto.MoodResult;
import com.moodtunes.model.Mood;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Lightweight, dependency-free sentiment analyzer.
 *
 * <p>It scores a journal entry on two axes — <b>valence</b> (how positive/negative)
 * and <b>energy</b> (how calm/intense) — using curated word lexicons, then maps the
 * resulting point on the valence/energy plane to a {@link Mood}. Simple negation
 * handling ("not happy") flips the valence of the following word.</p>
 */
@Service
public class SentimentAnalyzer {

    // Words that carry positive valence.
    private static final Map<String, Double> POSITIVE = Map.ofEntries(
            Map.entry("happy", 0.8), Map.entry("joy", 0.9), Map.entry("joyful", 0.9),
            Map.entry("love", 0.8), Map.entry("loved", 0.8), Map.entry("loving", 0.7),
            Map.entry("great", 0.7), Map.entry("good", 0.5), Map.entry("wonderful", 0.9),
            Map.entry("amazing", 0.9), Map.entry("awesome", 0.8), Map.entry("excited", 0.7),
            Map.entry("grateful", 0.7), Map.entry("thankful", 0.7), Map.entry("blessed", 0.7),
            Map.entry("hopeful", 0.6), Map.entry("proud", 0.6), Map.entry("delighted", 0.8),
            Map.entry("cheerful", 0.8), Map.entry("content", 0.5), Map.entry("peaceful", 0.5),
            Map.entry("calm", 0.4), Map.entry("relaxed", 0.5), Map.entry("smile", 0.6),
            Map.entry("smiled", 0.6), Map.entry("laugh", 0.7), Map.entry("laughed", 0.7),
            Map.entry("fun", 0.7), Map.entry("beautiful", 0.7), Map.entry("enjoy", 0.6),
            Map.entry("enjoyed", 0.6), Map.entry("win", 0.6), Map.entry("won", 0.6),
            Map.entry("success", 0.7), Map.entry("optimistic", 0.6), Map.entry("comfort", 0.4),
            Map.entry("warm", 0.4), Map.entry("safe", 0.4), Map.entry("satisfied", 0.6)
    );

    // Words that carry negative valence.
    private static final Map<String, Double> NEGATIVE = Map.ofEntries(
            Map.entry("sad", 0.8), Map.entry("unhappy", 0.7), Map.entry("depressed", 0.9),
            Map.entry("lonely", 0.7), Map.entry("alone", 0.5), Map.entry("cry", 0.7),
            Map.entry("cried", 0.7), Map.entry("crying", 0.7), Map.entry("tears", 0.6),
            Map.entry("hurt", 0.6), Map.entry("pain", 0.7), Map.entry("painful", 0.7),
            Map.entry("hopeless", 0.8), Map.entry("worthless", 0.8), Map.entry("empty", 0.6),
            Map.entry("tired", 0.4), Map.entry("exhausted", 0.5), Map.entry("loss", 0.6),
            Map.entry("lost", 0.5), Map.entry("grief", 0.8), Map.entry("miss", 0.5),
            Map.entry("broken", 0.7), Map.entry("heartbroken", 0.9), Map.entry("fail", 0.6),
            Map.entry("failed", 0.6), Map.entry("failure", 0.7), Map.entry("regret", 0.6),
            Map.entry("guilty", 0.6), Map.entry("ashamed", 0.6), Map.entry("disappointed", 0.6),
            Map.entry("awful", 0.7), Map.entry("terrible", 0.8), Map.entry("horrible", 0.8),
            Map.entry("bad", 0.5), Map.entry("worse", 0.6), Map.entry("worst", 0.8),
            Map.entry("hate", 0.8), Map.entry("hated", 0.8), Map.entry("angry", 0.7),
            Map.entry("furious", 0.9), Map.entry("rage", 0.9), Map.entry("annoyed", 0.5),
            Map.entry("frustrated", 0.6), Map.entry("anxious", 0.6), Map.entry("worried", 0.6),
            Map.entry("scared", 0.6), Map.entry("afraid", 0.6), Map.entry("fear", 0.7),
            Map.entry("stress", 0.6), Map.entry("stressed", 0.6), Map.entry("overwhelmed", 0.7),
            Map.entry("nervous", 0.5), Map.entry("panic", 0.8)
    );

    // Words that signal high energy / arousal regardless of valence.
    private static final Map<String, Double> HIGH_ENERGY = Map.ofEntries(
            Map.entry("excited", 0.8), Map.entry("energetic", 0.9), Map.entry("pumped", 0.9),
            Map.entry("thrilled", 0.8), Map.entry("ecstatic", 0.9), Map.entry("furious", 0.9),
            Map.entry("rage", 0.9), Map.entry("angry", 0.7), Map.entry("panic", 0.9),
            Map.entry("anxious", 0.7), Map.entry("stressed", 0.7), Map.entry("overwhelmed", 0.7),
            Map.entry("party", 0.8), Map.entry("dance", 0.7), Map.entry("dancing", 0.7),
            Map.entry("run", 0.6), Map.entry("running", 0.6), Map.entry("workout", 0.8),
            Map.entry("alive", 0.7), Map.entry("adrenaline", 0.9), Map.entry("celebrate", 0.8),
            Map.entry("scream", 0.8), Map.entry("loud", 0.6), Map.entry("wild", 0.7),
            Map.entry("fight", 0.7), Map.entry("nervous", 0.6), Map.entry("rush", 0.7)
    );

    // Words that signal low energy / calmness.
    private static final Map<String, Double> LOW_ENERGY = Map.ofEntries(
            Map.entry("calm", 0.9), Map.entry("peaceful", 0.9), Map.entry("relaxed", 0.9),
            Map.entry("quiet", 0.8), Map.entry("still", 0.7), Map.entry("rest", 0.7),
            Map.entry("resting", 0.7), Map.entry("sleep", 0.8), Map.entry("sleepy", 0.8),
            Map.entry("tired", 0.7), Map.entry("exhausted", 0.6), Map.entry("slow", 0.7),
            Map.entry("gentle", 0.8), Map.entry("soft", 0.7), Map.entry("serene", 0.9),
            Map.entry("mellow", 0.8), Map.entry("cozy", 0.8), Map.entry("lonely", 0.6),
            Map.entry("empty", 0.6), Map.entry("numb", 0.7), Map.entry("reflect", 0.7),
            Map.entry("reflecting", 0.7), Map.entry("thinking", 0.6), Map.entry("ponder", 0.7)
    );

    // Words that nudge towards a romantic reading.
    private static final Set<String> ROMANTIC = Set.of(
            "love", "loved", "loving", "romance", "romantic", "kiss", "kissed",
            "crush", "darling", "sweetheart", "date", "valentine", "affection",
            "embrace", "cuddle", "intimate", "partner", "boyfriend", "girlfriend"
    );

    private static final Set<String> NEGATIONS = Set.of(
            "not", "no", "never", "n't", "cannot", "without", "barely", "hardly", "isn't",
            "wasn't", "don't", "didn't", "doesn't", "won't", "can't"
    );

    private static final Set<String> INTENSIFIERS = Set.of(
            "very", "really", "so", "extremely", "incredibly", "totally", "absolutely",
            "deeply", "completely", "utterly", "super"
    );

    private static final Pattern TOKEN = Pattern.compile("[a-zA-Z']+");

    public MoodResult analyze(String text) {
        String safe = text == null ? "" : text.toLowerCase();
        List<String> tokens = tokenize(safe);

        double valenceSum = 0;
        double energySum = 0;
        int valenceHits = 0;
        int energyHits = 0;
        int romanticHits = 0;
        Set<String> matched = new LinkedHashSet<>();

        for (int i = 0; i < tokens.size(); i++) {
            String word = tokens.get(i);
            boolean negated = i > 0 && NEGATIONS.contains(tokens.get(i - 1));
            boolean intensified = i > 0 && INTENSIFIERS.contains(tokens.get(i - 1));
            double scale = intensified ? 1.5 : 1.0;

            if (POSITIVE.containsKey(word)) {
                double v = POSITIVE.get(word) * scale;
                valenceSum += negated ? -v : v;
                valenceHits++;
                matched.add(word);
            }
            if (NEGATIVE.containsKey(word)) {
                double v = NEGATIVE.get(word) * scale;
                valenceSum += negated ? v : -v;
                valenceHits++;
                matched.add(word);
            }
            if (HIGH_ENERGY.containsKey(word)) {
                energySum += HIGH_ENERGY.get(word);
                energyHits++;
            }
            if (LOW_ENERGY.containsKey(word)) {
                energySum -= LOW_ENERGY.get(word);
                energyHits++;
            }
            if (ROMANTIC.contains(word) && !negated) {
                romanticHits++;
            }
        }

        // Average then squash to keep scores bounded and stable for short texts.
        double valence = valenceHits == 0 ? 0 : clamp(valenceSum / Math.max(valenceHits, 2), -1, 1);
        // Energy axis: positive => energetic, negative => calm. Map to 0..1, default mid.
        double energyRaw = energyHits == 0 ? 0 : energySum / Math.max(energyHits, 2);
        double energy = clamp(0.5 + energyRaw / 2.0, 0, 1);

        int totalHits = valenceHits + energyHits;
        double confidence = clamp(totalHits / 6.0, 0, 1);
        if (totalHits == 0) {
            confidence = 0.0;
        }

        Mood mood = classify(valence, energy, romanticHits, totalHits);

        return new MoodResult(
                mood.name(),
                mood.getLabel(),
                mood.getDescription(),
                mood.getEmoji(),
                mood.getColor(),
                round(valence),
                round(energy),
                round(confidence),
                new ArrayList<>(matched)
        );
    }

    private Mood classify(double valence, double energy, int romanticHits, int totalHits) {
        if (totalHits == 0) {
            return Mood.NEUTRAL;
        }
        // A clear romantic signal takes precedence when valence isn't strongly negative.
        if (romanticHits >= 2 && valence > -0.2) {
            return Mood.ROMANTIC;
        }

        boolean positive = valence > 0.15;
        boolean negative = valence < -0.15;
        boolean highEnergy = energy > 0.62;
        boolean lowEnergy = energy < 0.4;

        if (positive) {
            if (highEnergy) return Mood.JOYFUL;
            if (lowEnergy) return Mood.CALM;
            return Mood.CONTENT;
        }
        if (negative) {
            if (highEnergy) {
                // High-arousal negativity: anger vs anxiety. Lean on energy magnitude.
                return energy > 0.78 ? Mood.ANGRY : Mood.ANXIOUS;
            }
            if (lowEnergy) return Mood.SAD;
            return Mood.SAD;
        }
        // Roughly neutral valence.
        if (highEnergy) return Mood.ENERGETIC;
        if (lowEnergy) return Mood.REFLECTIVE;
        return Mood.NEUTRAL;
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        var matcher = TOKEN.matcher(text);
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return tokens;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
