package com.kirobeta.app.data;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Home data, fetched live on every load: titles from the AniList GraphQL API and
 * English dub status from MyDubList (CC BY 4.0, https://mydublist.com).
 * load() blocks, so call it off the main thread.
 */
public final class AniListRepository {
    private static final String ENDPOINT = "https://graphql.anilist.co";
    private static final String DUBS =
            "https://raw.githubusercontent.com/Joelis57/MyDubList/main/dubs/confidence/normal/dubbed_english.json";

    private static final String FIELDS =
            "fragment m on Media { id idMal type isAdult countryOfOrigin title { english romaji } format status "
            + "episodes nextAiringEpisode { episode } coverImage { large extraLarge } bannerImage "
            + "description(asHtml: false) genres seasonYear startDate { year } averageScore siteUrl "
            + "trailer { id site } externalLinks { site url type language } }";

    private static final String LISTS_QUERY =
            "query {"
            + " trending: Page(perPage: 20) { media(type: ANIME, isAdult: false, sort: TRENDING_DESC) { ...m } }"
            + " newReleases: Page(perPage: 20) { media(type: ANIME, isAdult: false, status: RELEASING, popularity_greater: 2000, sort: START_DATE_DESC) { ...m } }"
            + " topAiring: Page(perPage: 8) { media(type: ANIME, isAdult: false, status: RELEASING, popularity_greater: 10000, sort: SCORE_DESC) { ...m } }"
            + " mostPopular: Page(perPage: 8) { media(type: ANIME, isAdult: false, sort: POPULARITY_DESC) { ...m } }"
            + " completed: Page(perPage: 8) { media(type: ANIME, isAdult: false, status: FINISHED, format: TV, popularity_greater: 10000, sort: END_DATE_DESC) { ...m } }"
            + " topMovies: Page(perPage: 20) { media(type: ANIME, isAdult: false, format: MOVIE, popularity_greater: 20000, sort: SCORE_DESC) { ...m } }"
            + " } " + FIELDS;

    private static final String ACTIVITY_QUERY =
            "query ($now: Int, $day: Int, $week: Int, $month: Int) {"
            + " latest: Page(perPage: 50) { airingSchedules(airingAt_lesser: $now, sort: TIME_DESC) { episode airingAt media { ...m } } }"
            + " today: Page(perPage: 50) { mediaTrends(date_greater: $day, sort: TRENDING_DESC) { media { ...m } } }"
            + " week: Page(perPage: 50) { mediaTrends(date_greater: $week, sort: TRENDING_DESC) { media { ...m } } }"
            + " month: Page(perPage: 50) { mediaTrends(date_greater: $month, sort: TRENDING_DESC) { media { ...m } } }"
            + " } " + FIELDS;

    public HomeFeed load() throws IOException {
        try {
            long now = System.currentTimeMillis() / 1000;
            JSONObject variables = new JSONObject()
                    .put("now", now)
                    .put("day", now - 2 * 86400)
                    .put("week", now - 7 * 86400)
                    .put("month", now - 30 * 86400);
            JSONObject raw = new JSONObject()
                    .put("lists", post(LISTS_QUERY, new JSONObject()))
                    .put("activity", post(ACTIVITY_QUERY, variables));
            // Dub badges are extra: the screen still works if this request fails.
            try {
                raw.put("dubs", getJson(DUBS));
            } catch (IOException | JSONException ignored) {
                raw.put("dubs", new JSONObject());
            }
            return parse(raw);
        } catch (JSONException error) {
            throw new IOException("AniList sent an unexpected response", error);
        }
    }

    private static JSONObject getJson(String url) throws IOException, JSONException {
        HttpURLConnection http = (HttpURLConnection) new URL(url).openConnection();
        try {
            http.setConnectTimeout(8000);
            http.setReadTimeout(10000);
            if (http.getResponseCode() != 200) throw new IOException("Dub list unavailable");
            return new JSONObject(read(http.getInputStream()));
        } finally {
            http.disconnect();
        }
    }

    private static JSONObject post(String query, JSONObject variables) throws IOException, JSONException {
        HttpURLConnection http = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        try {
            http.setConnectTimeout(15000);
            http.setReadTimeout(20000);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("Content-Type", "application/json");
            http.setRequestProperty("Accept", "application/json");
            http.setRequestProperty("User-Agent", "KiroBeta/0.3");
            byte[] body = new JSONObject().put("query", query).put("variables", variables)
                    .toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = http.getOutputStream()) {
                out.write(body);
            }
            int code = http.getResponseCode();
            if (code == 429) throw new IOException("AniList is busy. Try again in a minute");
            InputStream stream = code < 400 ? http.getInputStream() : http.getErrorStream();
            String text = stream == null ? "" : read(stream);
            if (code >= 400) {
                throw new IOException("AniList error " + code + ": " + text.substring(0, Math.min(200, text.length())));
            }
            return new JSONObject(text).getJSONObject("data");
        } finally {
            http.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        try (InputStream stream = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int n; (n = stream.read(buffer)) != -1; ) out.write(buffer, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static List<List<Anime>> allLists(HomeFeed f) {
        List<List<Anime>> lists = new ArrayList<>();
        lists.add(f.spotlight); lists.add(f.latestEpisodes); lists.add(f.trending);
        lists.add(f.newReleases); lists.add(f.topToday); lists.add(f.topWeek); lists.add(f.topMonth);
        lists.add(f.topAiring); lists.add(f.mostPopular); lists.add(f.completed); lists.add(f.topMovies);
        return lists;
    }

    static HomeFeed parse(JSONObject raw) throws JSONException {
        HomeFeed feed = new HomeFeed();
        JSONObject lists = raw.getJSONObject("lists");
        fill(feed.trending, lists, "trending", "media");
        fill(feed.newReleases, lists, "newReleases", "media");
        fill(feed.topAiring, lists, "topAiring", "media");
        fill(feed.mostPopular, lists, "mostPopular", "media");
        fill(feed.completed, lists, "completed", "media");
        fill(feed.topMovies, lists, "topMovies", "media");

        JSONObject activity = raw.getJSONObject("activity");
        fill(feed.latestEpisodes, activity, "latest", "airingSchedules");
        fill(feed.topToday, activity, "today", "mediaTrends");
        fill(feed.topWeek, activity, "week", "mediaTrends");
        fill(feed.topMonth, activity, "month", "mediaTrends");
        // The trend history can hold fewer than ten different titles; top up from trending.
        topUp(feed.topToday, feed.trending);
        topUp(feed.topWeek, feed.trending);
        topUp(feed.topMonth, feed.mostPopular);

        for (Anime a : feed.trending) {
            if (a.bannerUrl != null && feed.spotlight.size() < 6) feed.spotlight.add(a.copy());
        }

        JSONObject dubs = raw.optJSONObject("dubs");
        if (dubs != null) applyDubs(feed, dubs);
        return feed;
    }

    private static void topUp(List<Anime> target, List<Anime> extra) {
        for (Anime a : extra) {
            if (target.size() >= 10) break;
            if (!contains(target, a.id)) target.add(a.copy());
        }
        while (target.size() > 10) target.remove(target.size() - 1);
    }

    private static boolean contains(List<Anime> list, int id) {
        for (Anime a : list) if (a.id == id) return true;
        return false;
    }

    private static void fill(List<Anime> out, JSONObject data, String alias, String field) throws JSONException {
        JSONArray rows = data.getJSONObject(alias).getJSONArray(field);
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            JSONObject media = field.equals("media") ? row : row.optJSONObject("media");
            if (media == null || media.optBoolean("isAdult") || !"ANIME".equals(media.optString("type"))) continue;
            // The airing feed includes many short web series from elsewhere; keep Japanese releases.
            if (field.equals("airingSchedules") && !"JP".equals(media.optString("countryOfOrigin"))) continue;
            Anime a = anime(media);
            if (contains(out, a.id)) continue;
            if (field.equals("airingSchedules")) {
                a.latestEpisode = row.getInt("episode");
                a.airedAt = row.getLong("airingAt");
                a.episodesOut = Math.max(a.episodesOut, a.latestEpisode);
            }
            out.add(a);
        }
    }

    private static String text(JSONObject o, String key) {
        return o == null || o.isNull(key) ? null : o.optString(key);
    }

    private static Anime anime(JSONObject m) throws JSONException {
        Anime a = new Anime();
        a.id = m.getInt("id");
        JSONObject title = m.getJSONObject("title");
        a.title = text(title, "english") != null ? text(title, "english") : String.valueOf(text(title, "romaji"));
        String format = text(m, "format");
        a.format = format == null ? "Anime" : format.equals("MOVIE") ? "Movie"
                : format.equals("TV_SHORT") ? "TV short" : format.equals("SPECIAL") ? "Special"
                : format.equals("MUSIC") ? "Music" : format;
        a.malId = m.optInt("idMal", 0);
        a.coverUrl = text(m.optJSONObject("coverImage"), "large");
        a.heroUrl = text(m.optJSONObject("coverImage"), "extraLarge");
        a.bannerUrl = text(m, "bannerImage");
        String description = text(m, "description");
        if (description != null) {
            a.synopsis = description.replaceAll("<[^>]*>", " ").replace("&quot;", "\"")
                    .replace("&#039;", "'").replace("&amp;", "&").replaceAll("\\s+", " ").trim();
        }
        JSONArray genres = m.optJSONArray("genres");
        StringBuilder joined = new StringBuilder();
        for (int i = 0; genres != null && i < Math.min(3, genres.length()); i++) {
            if (i > 0) joined.append(", ");
            joined.append(genres.getString(i));
        }
        a.genres = joined.toString();
        a.year = m.optInt("seasonYear", 0);
        if (a.year == 0 && m.optJSONObject("startDate") != null) a.year = m.getJSONObject("startDate").optInt("year", 0);
        a.score = m.optInt("averageScore", 0);
        a.totalEpisodes = m.optInt("episodes", 0);
        JSONObject next = m.optJSONObject("nextAiringEpisode");
        String status = text(m, "status");
        if (next != null) a.episodesOut = Math.max(0, next.optInt("episode", 1) - 1);
        else if ("FINISHED".equals(status)) a.episodesOut = a.totalEpisodes;
        a.finished = "FINISHED".equals(status);
        a.siteUrl = text(m, "siteUrl");
        JSONObject trailer = m.optJSONObject("trailer");
        if (trailer != null && "youtube".equals(text(trailer, "site"))) {
            a.trailerUrl = "https://www.youtube.com/watch?v=" + trailer.optString("id");
        }
        JSONArray links = m.optJSONArray("externalLinks");
        List<String> seen = new ArrayList<>();
        for (int i = 0; links != null && i < links.length(); i++) {
            JSONObject link = links.getJSONObject(i);
            String site = text(link, "site");
            String url = text(link, "url");
            String language = text(link, "language");
            boolean english = language == null || language.equals("English");
            if ("STREAMING".equals(text(link, "type")) && english && url != null
                    && url.startsWith("http") && !seen.contains(site)) {
                seen.add(site);
                a.streams.add(new Anime.Link(site, url));
            }
        }
        return a;
    }

    private static void applyDubs(HomeFeed feed, JSONObject dubs) {
        Set<Integer> full = ids(dubs.optJSONArray("dubbed"));
        Set<Integer> partial = ids(dubs.optJSONArray("partial"));
        for (List<Anime> list : allLists(feed)) {
            for (Anime a : list) {
                a.hasEnglishDub = full.contains(a.malId) || partial.contains(a.malId);
                // A finished, fully dubbed title has every episode dubbed. Otherwise the count is unknown.
                a.dubCount = a.finished && full.contains(a.malId) ? a.totalEpisodes : 0;
            }
        }
    }

    private static Set<Integer> ids(JSONArray array) {
        Set<Integer> out = new HashSet<>();
        for (int i = 0; array != null && i < array.length(); i++) out.add(array.optInt(i));
        return out;
    }
}
