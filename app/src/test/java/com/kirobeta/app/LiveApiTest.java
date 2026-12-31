package com.kirobeta.app;

import static org.junit.Assert.assertFalse;

import com.kirobeta.app.data.AniListRepository;
import com.kirobeta.app.data.Anime;
import com.kirobeta.app.data.HomeFeed;

import org.junit.Test;

import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.List;

/** Calls the real AniList API and writes what came back to build/live-data.txt. */
public class LiveApiTest {
    @Test
    public void everySectionHasRealData() throws Exception {
        new java.io.File("build").mkdirs();
        HomeFeed feed;
        try (PrintWriter out = new PrintWriter("build/live-data.txt")) {
            try {
                feed = new AniListRepository().load();
            } catch (Exception e) {
                e.printStackTrace(out);
                throw e;
            }
            for (Field field : HomeFeed.class.getFields()) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                @SuppressWarnings("unchecked")
                List<Anime> list = (List<Anime>) field.get(feed);
                out.println(field.getName() + " (" + list.size() + ")");
                for (Anime a : list.subList(0, Math.min(4, list.size()))) {
                    out.println("   " + a.title + " | " + a.format + " | out " + a.episodesOut
                            + " | dub " + a.hasEnglishDub + " " + a.dubCount + " | streams " + a.streams.size());
                }
            }
        }
        org.junit.Assert.assertTrue("MyDubList gave no dub counts",
                feed.mostPopular.stream().anyMatch(a -> a.hasEnglishDub && a.dubCount > 0));
        for (Field field : HomeFeed.class.getFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                List<?> list = (List<?>) field.get(feed);
                assertFalse(field.getName() + " is empty", list.isEmpty());
                for (Object item : list) {
                    String format = ((Anime) item).format;
                    assertFalse(field.getName() + " has a book: " + format,
                            format.equals("MANGA") || format.equals("NOVEL") || format.equals("ONE_SHOT"));
                }
            }
        }
    }
}
