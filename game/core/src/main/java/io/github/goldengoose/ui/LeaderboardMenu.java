package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Array;
import io.github.goldengoose.world.Leaderboard;

// leaderboard book on the main menu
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
        if (open) update();
    }
    public boolean isOpen() { return open; }

    public void update() {
        loaded = false;
        Leaderboard.fetchTop(MAX_SHOWN, (newEntries, isOnline) -> {
            entries = newEntries;
            loaded = true;
        });
    }

    public void draw(SpriteBatch batch, Viewport hud) {
        if (!open) return;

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

    // same as the game over screen
    private String row(int i) {
        return (i + 1) + ". " + entries.get(i).name + "  -  " + entries.get(i).score;
    }

    public void dispose() {
        titleFont.dispose();
        bodyFont.dispose();
    }
}
