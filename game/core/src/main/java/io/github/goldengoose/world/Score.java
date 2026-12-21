package io.github.goldengoose.world;

public class Score {
    private static int score = 0;
    private static int lastSpend = 0;
    private static float secondsSinceSpend = Float.MAX_VALUE;

    public static void add(float amount) {
        score += amount;
    }

    public static boolean spend(int amount) {
        if (amount <= 0 || score < amount) return false;
        score -= amount;
        lastSpend = amount;
        secondsSinceSpend = 0f;
        return true;
    }

    public static int get() {
        return score;
    }

    public static int getLastSpend() {
        return lastSpend;
    }

    public static void update(float delta) {
        secondsSinceSpend += delta;
    }

    public static float secondsSinceSpend() {
        return secondsSinceSpend;
    }

    public static void reset() {
        score = 0;
        lastSpend = 0;
        secondsSinceSpend = Float.MAX_VALUE;
    }
}
