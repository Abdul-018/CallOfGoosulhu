package io.github.goldengoose.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.function.BiConsumer;

public class Leaderboard {
    private static final String PREFS_NAME = "call_of_goosulhu_leaderboard";
    private static final int MAX_ENTRIES = 10;
    private static final int MAX_NAME_LENGTH = 16;

    // fine to be public, the firestore rules protect it
    private static final String API_KEY = "AIzaSyCGVry0U3JddPKl8Em3Sz3ZUaP2lG-wGIE";
    private static final String FIRESTORE_URL =
        "https://firestore.googleapis.com/v1/projects/callofgoosulhu/databases/(default)/documents";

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

    // New code
    // saves online then gets the top 10, uses the local one if ur offline
    public static void submitAndFetch(String name, int score, BiConsumer<Array<Entry>, Boolean> onLoaded) {
        addScore(name, score);

        if (name == null || name.trim().isEmpty()) name = "new_player";
        name = name.trim();
        if (name.length() > MAX_NAME_LENGTH) name = name.substring(0, MAX_NAME_LENGTH);

        JsonValue fields = new JsonValue(JsonValue.ValueType.object);
        fields.addChild("name", field("stringValue", new JsonValue(name)));
        fields.addChild("score", field("integerValue", new JsonValue(String.valueOf(score))));
        JsonValue body = new JsonValue(JsonValue.ValueType.object);
        body.addChild("fields", fields);

        send(FIRESTORE_URL + "/scores?key=" + API_KEY, body, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                if (status != 200) {
                    Gdx.app.error("Leaderboard", "couldnt save score (" + status + "): " + response.getResultAsString());
                }
                fetchTop(onLoaded);
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("Leaderboard", "couldnt save score", t);
                fetchTop(onLoaded);
            }

            @Override
            public void cancelled() {
                fetchTop(onLoaded);
            }
        });
    }

    public static void fetchTop(BiConsumer<Array<Entry>, Boolean> onLoaded) {
        fetchTop(MAX_ENTRIES, onLoaded);
    }

    public static void fetchTop(int limit, BiConsumer<Array<Entry>, Boolean> onLoaded) {
        JsonValue body = new JsonReader().parse("{\"structuredQuery\":{"
            + "\"from\":[{\"collectionId\":\"scores\"}],"
            + "\"orderBy\":[{\"field\":{\"fieldPath\":\"score\"},\"direction\":\"DESCENDING\"}],"
            + "\"limit\":" + limit + "}}");

        send(FIRESTORE_URL + ":runQuery?key=" + API_KEY, body, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String result = response.getResultAsString();
                if (status != 200) {
                    Gdx.app.error("Leaderboard", "couldnt load leaderboard (" + status + "): " + result);
                    finish(onLoaded, load(), false);
                    return;
                }

                Array<Entry> entries = new Array<>();
                for (JsonValue row : new JsonReader().parse(result)) {
                    // empty rows come back with no document
                    JsonValue doc = row.get("document");
                    if (doc == null) continue;
                    JsonValue docFields = doc.get("fields");
                    entries.add(new Entry(docFields.get("name").getString("stringValue"),
                        Integer.parseInt(docFields.get("score").getString("integerValue"))));
                }
                finish(onLoaded, entries, true);
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("Leaderboard", "couldnt load leaderboard", t);
                finish(onLoaded, load(), false);
            }

            @Override
            public void cancelled() {
                finish(onLoaded, load(), false);
            }
        });
    }

    // replies are on another thread so go back to the game thread
    private static void finish(BiConsumer<Array<Entry>, Boolean> onLoaded, Array<Entry> entries, boolean online) {
        Gdx.app.postRunnable(() -> onLoaded.accept(entries, online));
    }

    private static void send(String url, JsonValue body, Net.HttpResponseListener listener) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(url);
        request.setHeader("Content-Type", "application/json");
        request.setContent(body.toJson(JsonWriter.OutputType.json));
        Gdx.net.sendHttpRequest(request, listener);
    }

    private static JsonValue field(String type, JsonValue value) {
        JsonValue field = new JsonValue(JsonValue.ValueType.object);
        field.addChild(type, value);
        return field;
    }
}
