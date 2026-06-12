package com.moodtunes.service;

import com.moodtunes.dto.Track;
import com.moodtunes.model.Mood;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A small curated catalog of well-known tracks per mood, used when Spotify
 * credentials are not configured (or the API is unreachable). Each entry links
 * to a real Spotify search so the "open in Spotify" action still does something
 * useful even without API access.
 */
@Component
public class FallbackTrackLibrary {

    private record Seed(String title, String artist) {}

    private static final Map<Mood, List<Seed>> CATALOG = Map.ofEntries(
            Map.entry(Mood.JOYFUL, List.of(
                    new Seed("Happy", "Pharrell Williams"),
                    new Seed("Can't Stop the Feeling!", "Justin Timberlake"),
                    new Seed("Walking on Sunshine", "Katrina & The Waves"),
                    new Seed("Good as Hell", "Lizzo"),
                    new Seed("Uptown Funk", "Mark Ronson ft. Bruno Mars"),
                    new Seed("September", "Earth, Wind & Fire"),
                    new Seed("Dancing Queen", "ABBA"),
                    new Seed("Best Day of My Life", "American Authors"))),
            Map.entry(Mood.CONTENT, List.of(
                    new Seed("Banana Pancakes", "Jack Johnson"),
                    new Seed("Put Your Records On", "Corinne Bailey Rae"),
                    new Seed("Sunday Morning", "Maroon 5"),
                    new Seed("Better Together", "Jack Johnson"),
                    new Seed("Bubbly", "Colbie Caillat"),
                    new Seed("Riptide", "Vance Joy"),
                    new Seed("Home", "Edward Sharpe & The Magnetic Zeros"),
                    new Seed("Holocene", "Bon Iver"))),
            Map.entry(Mood.CALM, List.of(
                    new Seed("Weightless", "Marconi Union"),
                    new Seed("Clair de Lune", "Claude Debussy"),
                    new Seed("Saturn", "Sleeping at Last"),
                    new Seed("Gymnopédie No. 1", "Erik Satie"),
                    new Seed("Bloom", "ODESZA"),
                    new Seed("Intro", "The xx"),
                    new Seed("An Ending (Ascent)", "Brian Eno"),
                    new Seed("Re:Stacks", "Bon Iver"))),
            Map.entry(Mood.ROMANTIC, List.of(
                    new Seed("At Last", "Etta James"),
                    new Seed("Make You Feel My Love", "Adele"),
                    new Seed("All of Me", "John Legend"),
                    new Seed("Lover", "Taylor Swift"),
                    new Seed("Thinking Out Loud", "Ed Sheeran"),
                    new Seed("Can't Help Falling in Love", "Elvis Presley"),
                    new Seed("Adorn", "Miguel"),
                    new Seed("Best Part", "Daniel Caesar ft. H.E.R."))),
            Map.entry(Mood.REFLECTIVE, List.of(
                    new Seed("The Night We Met", "Lord Huron"),
                    new Seed("Vincent", "Don McLean"),
                    new Seed("Skinny Love", "Bon Iver"),
                    new Seed("Liability", "Lorde"),
                    new Seed("Breathe Me", "Sia"),
                    new Seed("Motion Picture Soundtrack", "Radiohead"),
                    new Seed("Asleep", "The Smiths"),
                    new Seed("To Build a Home", "The Cinematic Orchestra"))),
            Map.entry(Mood.SAD, List.of(
                    new Seed("Someone Like You", "Adele"),
                    new Seed("Hurt", "Johnny Cash"),
                    new Seed("Fix You", "Coldplay"),
                    new Seed("The Sound of Silence", "Simon & Garfunkel"),
                    new Seed("Everybody Hurts", "R.E.M."),
                    new Seed("Jealous", "Labrinth"),
                    new Seed("All I Want", "Kodaline"),
                    new Seed("Exile", "Taylor Swift ft. Bon Iver"))),
            Map.entry(Mood.ANXIOUS, List.of(
                    new Seed("Breathin", "Ariana Grande"),
                    new Seed("Weightless", "Marconi Union"),
                    new Seed("Holocene", "Bon Iver"),
                    new Seed("Ocean Eyes", "Billie Eilish"),
                    new Seed("Slow Dancing in a Burning Room", "John Mayer"),
                    new Seed("Sunset Lover", "Petit Biscuit"),
                    new Seed("Strawberry Swing", "Coldplay"),
                    new Seed("Float On", "Modest Mouse"))),
            Map.entry(Mood.ANGRY, List.of(
                    new Seed("Killing in the Name", "Rage Against the Machine"),
                    new Seed("Break Stuff", "Limp Bizkit"),
                    new Seed("Bulls on Parade", "Rage Against the Machine"),
                    new Seed("Given Up", "Linkin Park"),
                    new Seed("Bodies", "Drowning Pool"),
                    new Seed("Du Hast", "Rammstein"),
                    new Seed("Chop Suey!", "System of a Down"),
                    new Seed("You're Going Down", "Sick Puppies"))),
            Map.entry(Mood.ENERGETIC, List.of(
                    new Seed("Titanium", "David Guetta ft. Sia"),
                    new Seed("Don't Stop Me Now", "Queen"),
                    new Seed("Levels", "Avicii"),
                    new Seed("Stronger", "Kanye West"),
                    new Seed("Power", "Kanye West"),
                    new Seed("Eye of the Tiger", "Survivor"),
                    new Seed("Lose Yourself", "Eminem"),
                    new Seed("Wake Me Up", "Avicii"))),
            Map.entry(Mood.NEUTRAL, List.of(
                    new Seed("Viva la Vida", "Coldplay"),
                    new Seed("Take Me Out", "Franz Ferdinand"),
                    new Seed("Mr. Brightside", "The Killers"),
                    new Seed("Electric Feel", "MGMT"),
                    new Seed("Pumped Up Kicks", "Foster the People"),
                    new Seed("Feel It Still", "Portugal. The Man"),
                    new Seed("Dog Days Are Over", "Florence + The Machine"),
                    new Seed("Tongue Tied", "Grouplove")))
    );

    public List<Track> forMood(Mood mood, int limit) {
        List<Seed> seeds = CATALOG.getOrDefault(mood, CATALOG.get(Mood.NEUTRAL));
        List<Track> tracks = new ArrayList<>();
        for (int i = 0; i < seeds.size() && tracks.size() < limit; i++) {
            Seed s = seeds.get(i);
            String search = (s.title() + " " + s.artist()).replace(" ", "%20");
            tracks.add(new Track(
                    "fallback-" + mood.name().toLowerCase() + "-" + i,
                    s.title(),
                    List.of(s.artist()),
                    "",
                    null,
                    null,
                    "https://open.spotify.com/search/" + search,
                    null
            ));
        }
        return tracks;
    }
}
