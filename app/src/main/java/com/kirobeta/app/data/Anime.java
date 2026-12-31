package com.kirobeta.app.data;

/** One title. Pure Java, so it can be shared with any backend code. */
public final class Anime {
    public enum Type {
        TV("TV"), MOVIE("Movie"), OVA("OVA"), ONA("ONA");

        private final String label;

        Type(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    private final String id;
    private final String title;
    private final Type type;
    private final int subCount;
    private final int dubCount;
    private final int totalEpisodes;
    private final int year;
    private final String genres;
    private final String synopsis;
    private final String coverUrl; // null shows the drawn placeholder

    public Anime(String id, String title, Type type, int subCount, int dubCount,
                 int totalEpisodes, int year, String genres, String synopsis, String coverUrl) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.subCount = subCount;
        this.dubCount = dubCount;
        this.totalEpisodes = totalEpisodes;
        this.year = year;
        this.genres = genres;
        this.synopsis = synopsis;
        this.coverUrl = coverUrl;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Type getType() { return type; }
    public int getSubCount() { return subCount; }
    public int getDubCount() { return dubCount; }
    public int getTotalEpisodes() { return totalEpisodes; }
    public int getYear() { return year; }
    public String getGenres() { return genres; }
    public String getSynopsis() { return synopsis; }
    public String getCoverUrl() { return coverUrl; }
}
