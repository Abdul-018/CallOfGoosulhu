package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Achievements;
import io.github.goldengoose.world.Leaderboard;

// leaderboard & achievements book on the main menu
public class LeaderboardMenu {
    private static final float SCALE_X = 6f;
    private static final float SCALE_Y = 4.5f;
    private static final float LEFT_PAGE_X = 12f;
    private static final float PAGE_X = 51f;
    private static final float PAGE_Y = 18f;
    private static final float PAGE_WIDTH = 28f;
    private static final float PAGE_HEIGHT = 46f;
    private static final float PAGE_PADDING = 2f;
    private static final Color INK = new Color(0.23f, 0.15f, 0.2f, 1f);
    private static final Color INK_FADED = new Color(0.23f, 0.15f, 0.2f, 0.4f);

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 18);
    private final GlyphLayout layout = new GlyphLayout();

    private final Texture texture;
    private boolean open = false;
    private boolean showingAchievements = false;
    private Array<Leaderboard.Entry> entries = new Array<>();
    private boolean loaded = false;
    private static final int MAX_SHOWN = 16;
    private static final float LINE_SPACING = 2.8f;
    private final float baseScaleX;
    private final float baseScaleY;

    public LeaderboardMenu(Texture texture) {
        this.texture = texture;
        baseScaleX = bodyFont.getData().scaleX;
        baseScaleY = bodyFont.getData().scaleY;
    }

    public void setOpen(boolean open) {
        this.open = open;
        if (open) {
            showingAchievements = false;
            update();
        }
    }

    public boolean isOpen() { return open; }

    public boolean isShowingAchievements() { return showingAchievements; }

    public void togglePage() {
        showingAchievements = !showingAchievements;
        if (showingAchievements) {
            Achievements.load();
        }
    }

    public void update() {
        loaded = false;
        Achievements.load();
        Leaderboard.fetchTop(MAX_SHOWN, (newEntries, isOnline) -> {
            entries = newEntries;
            loaded = true;
        });
    }

    public void draw(SpriteBatch batch, Viewport hud) {
        if (!open) return;

        // Allow toggling with TAB or Left/Right arrow keys
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)
                || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            togglePage();
        }

        float screenWidth = hud.getWorldWidth();
        float screenHeight = hud.getWorldHeight();

        float width = texture.getWidth() * SCALE_X;
        float height = texture.getHeight() * SCALE_Y;

        float x = (screenWidth - width) / 2f;
        float y = (screenHeight - height) / 2f;

        batch.flush();
        ScreenUtils.clear(Color.BLACK);
        batch.draw(texture, x, y, width, height);

        float pageWidth = (PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;
        float pageBottom = y + (PAGE_Y + PAGE_PADDING) * SCALE_Y;

        float leftPageX = x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = x + (PAGE_X + PAGE_PADDING) * SCALE_X;

        if (!showingAchievements) {
            drawLeaderboardPages(batch, leftPageX, rightPageX, pageTop, pageBottom, pageWidth);
        } else {
            drawAchievementPages(batch, leftPageX, rightPageX, pageTop, pageBottom, pageWidth);
        }

        // Toggle prompt at the top center above the book
        String hint = showingAchievements
            ? "[TAB / ← →]  Leaderboard"
            : "[TAB / ← →]  Achievements";
        bodyFont.getData().setScale(baseScaleX, baseScaleY);
        layout.setText(bodyFont, hint, Color.WHITE, width, Align.center, false);
        bodyFont.draw(batch, layout, x, y + height + 16f + layout.height);
    }

    private void drawLeaderboardPages(SpriteBatch batch, float leftPageX, float rightPageX,
                                      float pageTop, float pageBottom, float pageWidth) {
        layout.setText(titleFont, "Leaderboard", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float bodyTop = pageTop - layout.height - 12f;

        // shrinks the text if a name is too long
        bodyFont.getData().setScale(baseScaleX, baseScaleY);
        float widest = 0f;
        for (int i = 0; i < entries.size; i++) {
            layout.setText(bodyFont, row(i));
            widest = Math.max(widest, layout.width);
        }
        float fit = widest > pageWidth ? pageWidth / widest : 1f;
        bodyFont.getData().setScale(baseScaleX * fit, baseScaleY * fit);
        bodyFont.getData().setLineHeight(bodyFont.getCapHeight() * 2f * LINE_SPACING);

        // left page first then the right
        int perPage = Math.max(1, (int) ((bodyTop - pageBottom) / bodyFont.getLineHeight()));
        perPage = Math.min(perPage, MAX_SHOWN / 2);
        drawRows(batch, 0, perPage, leftPageX, bodyTop, pageWidth);
        drawRows(batch, perPage, perPage, rightPageX, bodyTop, pageWidth);
        bodyFont.getData().setScale(baseScaleX, baseScaleY);
    }

    private void drawAchievementPages(SpriteBatch batch, float leftPageX, float rightPageX,
                                      float pageTop, float pageBottom, float pageWidth) {
        layout.setText(titleFont, "Achievements", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float bodyTop = pageTop - layout.height - 12f;

        Array<Achievements.Achievement> list = Achievements.getAll();
        int half = (list.size + 1) / 2;

        bodyFont.getData().setScale(baseScaleX, baseScaleY);
        bodyFont.getData().setLineHeight(bodyFont.getCapHeight() * 2f * 1.4f);

        drawAchievementList(batch, list, 0, half, leftPageX, bodyTop, pageWidth);
        drawAchievementList(batch, list, half, list.size, rightPageX, bodyTop, pageWidth);
    }

    private void drawAchievementList(SpriteBatch batch, Array<Achievements.Achievement> list,
                                     int start, int end, float pageX, float topY, float pageWidth) {
        float y = topY;
        for (int i = start; i < end; i++) {
            Achievements.Achievement a = list.get(i);
            Color color = a.unlocked ? INK : INK_FADED;
            String prefix = a.unlocked ? "[X] " : "[ ] ";

            layout.setText(bodyFont, prefix + a.title + "\n" + a.description, color, pageWidth, Align.left, true);
            bodyFont.draw(batch, layout, pageX, y);
            y -= layout.height + 14f;
        }
    }

    private void drawRows(SpriteBatch batch, int start, int perPage, float pageX, float bodyTop, float pageWidth) {
        String text = "";
        int end = Math.min(start + perPage, entries.size);
        for (int i = start; i < end; i++) {
            text += row(i) + "\n";
        }
        if (loaded && start == 0 && text.isEmpty()) text = "No scores yet";

        layout.setText(bodyFont, text, INK, pageWidth, Align.left, false);
        bodyFont.draw(batch, layout, pageX, bodyTop);
    }

    private String row(int i) {
        return (i + 1) + ". " + entries.get(i).name + "  -  " + entries.get(i).score;
    }

    public void dispose() {
        titleFont.dispose();
        bodyFont.dispose();
    }
}