package com.kirobeta.app.data;

import com.kirobeta.app.data.Anime.Type;

import java.util.ArrayList;
import java.util.List;

/** Made-up titles so the screen can be judged before a real source is connected. */
public final class SampleRepository implements AnimeRepository {
    private final List<Anime> all = new ArrayList<>();

    public SampleRepository() {
        add("Ashen Grimoire", Type.TV, 13, 10, 24, 2026, "Action, Fantasy",
                "A boy born without magic picks up a book that answers only to him.");
        add("Tidebound", Type.TV, 8, 6, 12, 2026, "Adventure, Drama",
                "Two siblings chart a sea that redraws its coastline every night.");
        add("Neon Courier", Type.ONA, 6, 6, 10, 2026, "Sci-fi, Thriller",
                "A delivery rider carries a package that remembers her name.");
        add("Paper Lantern Club", Type.TV, 11, 4, 12, 2026, "Slice of life",
                "Four students keep a festival alive after the town gives up on it.");
        add("Iron Orchard", Type.TV, 24, 24, 24, 2025, "Mecha, War",
                "Farmers rebuild abandoned war machines to defend the harvest.");
        add("Moonlit Ledger", Type.TV, 5, 2, 13, 2026, "Mystery",
                "A night-shift accountant finds debts owed by spirits.");
        add("Skyward Nine", Type.TV, 17, 15, 25, 2026, "Sports",
                "A volleyball team with one court and nine players aims for nationals.");
        add("The Last Cartographer", Type.MOVIE, 1, 1, 1, 2026, "Fantasy",
                "An old mapmaker sets out to draw the one place she never found.");
        add("Crimson Relay", Type.TV, 12, 12, 12, 2025, "Action",
                "Runners pass a cursed baton across a city before sunrise.");
        add("Winter Signal", Type.MOVIE, 1, 0, 1, 2026, "Romance, Drama",
                "A radio message arrives ten years after it was sent.");
        add("Gearheart", Type.OVA, 3, 3, 4, 2025, "Sci-fi",
                "A clockmaker's apprentice repairs an android with no records.");
        add("Foxfire Academy", Type.TV, 22, 18, 26, 2026, "Comedy, Supernatural",
                "Exam week is harder when half the class can shapeshift.");
    }

    private void add(String title, Type type, int sub, int dub, int total, int year,
                     String genres, String synopsis) {
        all.add(new Anime("a" + all.size(), title, type, sub, dub, total, year, genres,
                synopsis, null));
    }

    private List<Anime> pick(int... indexes) {
        List<Anime> out = new ArrayList<>();
        for (int i : indexes) out.add(all.get(i));
        return out;
    }

    @Override
    public HomeFeed loadHome() {
        return new HomeFeed(
                pick(0, 2, 1, 6),                              // spotlight
                pick(0, 1, 2, 3, 5, 6, 11, 4, 8, 10, 9, 7),    // latest episodes
                pick(2, 0, 6, 11, 1, 5, 3, 8),                 // trending
                pick(5, 9, 7, 2, 1, 3),                        // new releases
                pick(0, 2, 5, 1, 6, 11, 3, 8, 4, 10),          // top today
                pick(6, 0, 11, 2, 4, 1, 8, 5, 10, 3),          // top week
                pick(4, 6, 0, 8, 11, 7, 2, 1, 3, 10),          // top month
                pick(0, 11, 6, 1, 3),                          // top airing
                pick(4, 0, 8, 6, 11),                          // most popular
                pick(4, 8, 7, 9),                              // completed
                pick(7, 9)                                     // top movies
        );
    }
}
