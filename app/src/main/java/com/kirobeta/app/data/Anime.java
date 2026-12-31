package com.kirobeta.app.data;

import java.util.ArrayList;
import java.util.List;

/** One title as returned by AniList. */
public final class Anime {
    public static final class Link {
        public final String site;
        public final String url;

        Link(String site, String url) {
            this.site = site;
            this.url = url;
        }
    }

    public int id;
    public int malId;               // used to look up MyDubList
    public String title = "";
    public String format = "";      // TV, Movie, OVA...
    public String coverUrl;         // card size
    public String heroUrl;          // full size
    public String bannerUrl;        // may be null
    public String synopsis = "";
    public String genres = "";
    public int year;                // 0 when unknown
    public int score;               // 0..100, 0 when unrated
    public int episodesOut;         // episodes aired so far
    public int totalEpisodes;       // 0 when not announced
    public boolean finished;
    public boolean hasEnglishDub;   // dubbed or partly dubbed, per MyDubList
    public int dubCount;            // known only for finished, fully dubbed titles
    public int latestEpisode;       // set only in the latest episodes list
    public long airedAt;            // epoch seconds, latest episodes only
    public String trailerUrl;       // may be null
    public String siteUrl;
    public final List<Link> streams = new ArrayList<>();

    Anime copy() {
        Anime a = new Anime();
        a.id = id; a.malId = malId; a.title = title; a.format = format; a.coverUrl = coverUrl;
        a.heroUrl = heroUrl; a.bannerUrl = bannerUrl; a.synopsis = synopsis; a.genres = genres;
        a.year = year; a.score = score; a.episodesOut = episodesOut; a.totalEpisodes = totalEpisodes;
        a.finished = finished; a.trailerUrl = trailerUrl; a.siteUrl = siteUrl;
        a.streams.addAll(streams);
        return a;
    }
}
