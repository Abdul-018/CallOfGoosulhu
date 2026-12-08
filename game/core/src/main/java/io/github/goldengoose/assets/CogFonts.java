package io.github.goldengoose.assets;

/**
 * The fonts the game uses, each linked to its file.
 */
public enum CogFonts {
    UNCIALANTIQUA("fonts/EB_Garamond/static/EBGaramond-Medium.ttf");

    private final String path;
    CogFonts(final String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return path;
    }
}
