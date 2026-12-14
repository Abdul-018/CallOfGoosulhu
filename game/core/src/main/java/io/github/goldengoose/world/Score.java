package io.github.goldengoose.world;

public class Score {
    private static int score = 0;

    public static void add(float amount) {
        score += amount;
    }

    public static int get() {
        return score;
    }

    public static void reset() {
        score = 0;
    }
}
