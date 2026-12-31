package com.kirobeta.app.data;

import java.util.List;

/** Everything the home screen shows. */
public final class HomeFeed {
    private final List<Anime> spotlight, latestEpisodes, trending, newReleases,
            topToday, topWeek, topMonth, topAiring, mostPopular, completed, topMovies;

    public HomeFeed(List<Anime> spotlight, List<Anime> latestEpisodes, List<Anime> trending,
                    List<Anime> newReleases, List<Anime> topToday, List<Anime> topWeek,
                    List<Anime> topMonth, List<Anime> topAiring, List<Anime> mostPopular,
                    List<Anime> completed, List<Anime> topMovies) {
        this.spotlight = spotlight;
        this.latestEpisodes = latestEpisodes;
        this.trending = trending;
        this.newReleases = newReleases;
        this.topToday = topToday;
        this.topWeek = topWeek;
        this.topMonth = topMonth;
        this.topAiring = topAiring;
        this.mostPopular = mostPopular;
        this.completed = completed;
        this.topMovies = topMovies;
    }

    public List<Anime> getSpotlight() { return spotlight; }
    public List<Anime> getLatestEpisodes() { return latestEpisodes; }
    public List<Anime> getTrending() { return trending; }
    public List<Anime> getNewReleases() { return newReleases; }
    public List<Anime> getTopToday() { return topToday; }
    public List<Anime> getTopWeek() { return topWeek; }
    public List<Anime> getTopMonth() { return topMonth; }
    public List<Anime> getTopAiring() { return topAiring; }
    public List<Anime> getMostPopular() { return mostPopular; }
    public List<Anime> getCompleted() { return completed; }
    public List<Anime> getTopMovies() { return topMovies; }
}
