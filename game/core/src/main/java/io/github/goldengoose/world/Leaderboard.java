package io.github.goldengoose.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;

public class Leaderboard {
    private static final String PREFS_NAME = "call_of_goosulhu_leaderboard";
    private static final int MAX_ENTRIES = 10;

    public static class Entry {
        public final String name;
        public final int score;

        public Entry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }

    public static Array<Entry> load() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        Array<Entry> entries = new Array<>();
        int count = prefs.getInteger("count", 0);
        int i = 0;
        while (i < count) {
            entries.add(new Entry(prefs.getString("name" + i, "new_player"), prefs.getInteger("score" + i, 0)));
            i++;
        }
        return entries;
    }

    public static void addScore(String name, int score) {
        if (name == null || name.trim().isEmpty()) {
            name = "new_player";
        }

        Array<Entry> entries = load();
        entries.add(new Entry(name.trim(), score));
        entries.sort((a, b) -> b.score - a.score);
        if (entries.size > MAX_ENTRIES) {
            entries.truncate(MAX_ENTRIES);
        }

        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.clear();
        prefs.putInteger("count", entries.size);
        for (int i = 0; i < entries.size; i++) {
            prefs.putString("name" + i, entries.get(i).name);
            prefs.putInteger("score" + i, entries.get(i).score);
        }
        prefs.flush();
    }
}
