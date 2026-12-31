package com.kirobeta.app.data;

import java.util.ArrayList;
import java.util.List;

/** Everything the home screen shows. */
public final class HomeFeed {
    public final List<Anime> spotlight = new ArrayList<>();
    public final List<Anime> latestEpisodes = new ArrayList<>();
    public final List<Anime> trending = new ArrayList<>();
    public final List<Anime> newReleases = new ArrayList<>();
    public final List<Anime> topToday = new ArrayList<>();
    public final List<Anime> topWeek = new ArrayList<>();
    public final List<Anime> topMonth = new ArrayList<>();
    public final List<Anime> topAiring = new ArrayList<>();
    public final List<Anime> mostPopular = new ArrayList<>();
    public final List<Anime> completed = new ArrayList<>();
    public final List<Anime> topMovies = new ArrayList<>();
    /** True when the network failed and this is an older saved copy. */
    public boolean stale;
}
