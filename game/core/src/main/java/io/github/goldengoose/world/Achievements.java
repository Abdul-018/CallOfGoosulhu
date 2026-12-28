package io.github.goldengoose.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import io.github.goldengoose.ui.AchievementPopup;

public class Achievements {
    private static final String JSON_FILE = "achievements.json";
    private static final Json json = new Json(JsonWriter.OutputType.json);

    //NEW class for achievements

    // persistent stats
    public static int geeseDispersed = 0;
    public static int itemsUsed = 0;
    public static int gamesWon = 0;
    public static int bestScore = 0;

    // current run stat (not saved across sessions)
    public static int inventorySpace = 0;

    public static class AchievementData {
        public int geeseDispersed;
        public int itemsUsed;
        public int gamesWon;
        public int bestScore;

        public AchievementData() {}

        public AchievementData(int geeseDispersed, int itemsUsed, int gamesWon, int bestScore) {
            this.geeseDispersed = geeseDispersed;
            this.itemsUsed = itemsUsed;
            this.gamesWon = gamesWon;
            this.bestScore = bestScore;
        }
    }

    public static class Achievement {
        public final String title;
        public final String description;
        public final boolean unlocked;
        public final int current;
        public final int goal;

        public Achievement(String title, String description, int current, int goal) {
            this.title = title;
            this.description = description;
            this.current = Math.min(current, goal);
            this.goal = goal;
            this.unlocked = current >= goal;
        }
    }

    public static void load() {
        FileHandle file = Gdx.files.local(JSON_FILE);
        if (!file.exists()) {
            return;
        }

        try {
            AchievementData data = json.fromJson(AchievementData.class, file);
            if (data != null) {
                geeseDispersed = data.geeseDispersed;
                itemsUsed = data.itemsUsed;
                gamesWon = data.gamesWon;
                bestScore = data.bestScore;
            }
        } catch (Exception e) {
            Gdx.app.error("Achievements", "Failed to load " + JSON_FILE, e);
        }
    }

    public static void save() {
        try {
            AchievementData data = new AchievementData(geeseDispersed, itemsUsed, gamesWon, bestScore);
            String output = json.prettyPrint(data);
            Gdx.files.local(JSON_FILE).writeString(output, false, "UTF-8");
        } catch (Exception e) {
            Gdx.app.error("Achievements", "Failed to save " + JSON_FILE, e);
        }
    }

    public static void recordGooseDispersed() {
        geeseDispersed++;

        // Each achievement has a check to see if it has been achieved
        // If the achievement is achieved, a call to popup is made, displaying the name of the achievement
        Achievement gooseShooer = getAll().get(1);

        if (geeseDispersed == gooseShooer.goal){
            AchievementPopup.show(gooseShooer.title.toUpperCase(), gooseShooer.description);
        }

        save();
    }

    public static void recordItemUsed() {
        itemsUsed++;

        Achievement itemCollector = getAll().get(2);

        if (itemsUsed == itemCollector.goal){
            AchievementPopup.show(itemCollector.title.toUpperCase(), itemCollector.description);
        }

        save();
    }

    public static void recordGameWon(int score) {
        gamesWon++;

        if (score > bestScore) {
            bestScore = score;
        }

        Achievement veteran = getAll().get(4);
        Achievement firstEscape = getAll().get(0);

        if (gamesWon == veteran.goal){
            AchievementPopup.show(veteran.title.toUpperCase(), veteran.description);
        }else if (gamesWon == 1){
            AchievementPopup.show(firstEscape.title.toUpperCase(), firstEscape.description);
        }

        save();
    }

    public static void recordScore(int score) {
        if (score > bestScore) {
            bestScore = score;

            Achievement highRoller = getAll().get(3);
            if (score == highRoller.goal){
                AchievementPopup.show(highRoller.title.toUpperCase(), highRoller.description);
            }

            save();
        }
    }

    public static void setInventorySpace(int freeSlots) {
        inventorySpace = freeSlots;
    }

    public static Array<Achievement> getAll() {
        Array<Achievement> list = new Array<>();
        list.add(new Achievement("First Escape", "Escape through the portal", gamesWon, 1));
        list.add(new Achievement("Goose Shooer", "Disperse 10 geese", geeseDispersed, 10));
        list.add(new Achievement("Item Collector", "Use 5 items", itemsUsed, 5));
        list.add(new Achievement("High Roller", "Reach a score of 1000", bestScore, 1000));
        list.add(new Achievement("Veteran", "Win 3 games", gamesWon, 3));
        return list;
    }

    public static void reset(){
        geeseDispersed = 0;
        itemsUsed = 0;
        gamesWon = 0;
        bestScore = 0;
        inventorySpace = 0;

        save();

    }
}