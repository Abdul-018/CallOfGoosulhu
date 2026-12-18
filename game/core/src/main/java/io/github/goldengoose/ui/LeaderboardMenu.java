package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Achievements;
import io.github.goldengoose.world.Leaderboard;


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

    private static final int MAX_SHOWN = 16;
    private static final float LINE_SPACING = 2.8f;


    private static final float ICON_SIZE = 72f;
    private static final float ICON_GAP = 16f;
    private static final float ICON_MARGIN_LEFT = 18f;

    // achievements pagination
    private static final int ACHIEVEMENTS_PER_PAGE = 3; // 3 on left + 3 on right = 6 per spread
    private static final int ACHIEVEMENTS_PER_SPREAD = ACHIEVEMENTS_PER_PAGE * 2;

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 18);
    private final GlyphLayout layout = new GlyphLayout();

    private final Texture bookTexture;
    private final Texture leaderboardIcon;
    private final Texture achievementsIcon;

    private final Rectangle leaderboardTabBounds = new Rectangle();
    private final Rectangle achievementsTabBounds = new Rectangle();
    private final Rectangle prevPageBounds = new Rectangle();
    private final Rectangle nextPageBounds = new Rectangle();
    private final Vector2 touchPos = new Vector2();

    private boolean open = false;
    private boolean showingAchievements = false;
    private int achievementSpread = 0;

    private Array<Leaderboard.Entry> entries = new Array<>();
    private boolean loaded = false;
    private final float baseScaleX;
    private final float baseScaleY;
    private final Texture whitePixel;
    private static final Color CARD_UNLOCKED = new Color(0.92f, 0.84f, 0.62f, 0.85f);
    private static final Color CARD_LOCKED   = new Color(0.75f, 0.68f, 0.56f, 0.45f);
    private static final Color BORDER_GOLD   = new Color(0.72f, 0.52f, 0.14f, 1f);
    private static final Color BORDER_MUTED  = new Color(0.38f, 0.30f, 0.24f, 0.6f);
    private static final Color BAR_BG        = new Color(0.25f, 0.18f, 0.14f, 0.35f);
    private static final Color BAR_FILL      = new Color(0.72f, 0.18f, 0.18f, 1f);
    private static final Color BAR_DONE      = new Color(0.78f, 0.58f, 0.12f, 1f);

    public LeaderboardMenu(Texture bookTexture, Texture leaderboardIcon, Texture achievementsIcon) {
        this.bookTexture = bookTexture;
        this.leaderboardIcon = leaderboardIcon;
        this.achievementsIcon = achievementsIcon;
        baseScaleX = bodyFont.getData().scaleX;
        baseScaleY = bodyFont.getData().scaleY;
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
    }

    public void setOpen(boolean open) {
        this.open = open;
        if (open) {
            showingAchievements = false;
            achievementSpread = 0;
            update();
        }
    }

    public boolean isOpen() { return open; }
    public boolean isShowingAchievements() { return showingAchievements; }

    public void showLeaderboard() {
        showingAchievements = false;
    }

    public void showAchievements() {
        if (!showingAchievements) {
            showingAchievements = true;
            achievementSpread = 0;
            Achievements.load();
        }
    }

    public void togglePage() {
        if (showingAchievements) {
            showLeaderboard();
        } else {
            showAchievements();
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

        float screenWidth = hud.getWorldWidth();
        float screenHeight = hud.getWorldHeight();

        float width = bookTexture.getWidth() * SCALE_X;
        float height = bookTexture.getHeight() * SCALE_Y;

        float x = (screenWidth - width) / 2f;
        float y = (screenHeight - height) / 2f;

        float totalTabsHeight = ICON_SIZE * 2f + ICON_GAP;
        float tabsX = x - ICON_SIZE - ICON_MARGIN_LEFT;
        float topTabY = y + (height + totalTabsHeight) / 2f - ICON_SIZE;

        leaderboardTabBounds.set(tabsX, topTabY, ICON_SIZE, ICON_SIZE);
        achievementsTabBounds.set(tabsX, topTabY - ICON_GAP - ICON_SIZE, ICON_SIZE, ICON_SIZE);

        handleInput(hud);

        batch.flush();
        ScreenUtils.clear(Color.BLACK);
        batch.draw(bookTexture, x, y, width, height);

        batch.setColor(showingAchievements ? 0.45f : 1f, showingAchievements ? 0.45f : 1f, showingAchievements ? 0.45f : 1f, 1f);
        batch.draw(leaderboardIcon, leaderboardTabBounds.x, leaderboardTabBounds.y, ICON_SIZE, ICON_SIZE);

        batch.setColor(showingAchievements ? 1f : 0.45f, showingAchievements ? 1f : 0.45f, showingAchievements ? 1f : 0.45f, 1f);
        batch.draw(achievementsIcon, achievementsTabBounds.x, achievementsTabBounds.y, ICON_SIZE, ICON_SIZE);
        batch.setColor(Color.WHITE);

        float pageWidth = (PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;
        float pageBottom = y + (PAGE_Y + PAGE_PADDING) * SCALE_Y;

        float leftPageX = x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = x + (PAGE_X + PAGE_PADDING) * SCALE_X;

        if (!showingAchievements) {
            drawLeaderboardPages(batch, leftPageX, rightPageX, pageTop, pageBottom, pageWidth);
        } else {
            drawAchievementPages(batch, x, y, width, leftPageX, rightPageX, pageTop, pageBottom, pageWidth);
        }
    }

    private void handleInput(Viewport hud) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            togglePage();
        }

        if (showingAchievements) {
            int totalSpreads = getTotalAchievementSpreads();
            if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && achievementSpread > 0) {
                achievementSpread--;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && achievementSpread < totalSpreads - 1) {
                achievementSpread++;
            }
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            hud.unproject(touchPos);

            if (leaderboardTabBounds.contains(touchPos)) {
                showLeaderboard();
            } else if (achievementsTabBounds.contains(touchPos)) {
                showAchievements();
            } else if (showingAchievements) {
                int totalSpreads = getTotalAchievementSpreads();
                if (prevPageBounds.contains(touchPos) && achievementSpread > 0) {
                    achievementSpread--;
                } else if (nextPageBounds.contains(touchPos) && achievementSpread < totalSpreads - 1) {
                    achievementSpread++;
                }
            }
        }
    }

    private int getTotalAchievementSpreads() {
        int count = Achievements.getAll().size;
        return Math.max(1, (int) Math.ceil(count / (float) ACHIEVEMENTS_PER_SPREAD));
    }

    private void drawLeaderboardPages(SpriteBatch batch, float leftPageX, float rightPageX,
                                      float pageTop, float pageBottom, float pageWidth) {
        layout.setText(titleFont, "Leaderboard", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float bodyTop = pageTop - layout.height - 12f;

        bodyFont.getData().setScale(baseScaleX, baseScaleY);
        float widest = 0f;
        for (int i = 0; i < entries.size; i++) {
            layout.setText(bodyFont, row(i));
            widest = Math.max(widest, layout.width);
        }
        float fit = widest > pageWidth ? pageWidth / widest : 1f;
        bodyFont.getData().setScale(baseScaleX * fit, baseScaleY * fit);
        bodyFont.getData().setLineHeight(bodyFont.getCapHeight() * 2f * LINE_SPACING);

        int perPage = Math.max(1, (int) ((bodyTop - pageBottom) / bodyFont.getLineHeight()));
        perPage = Math.min(perPage, MAX_SHOWN / 2);
        drawRows(batch, 0, perPage, leftPageX, bodyTop, pageWidth);
        drawRows(batch, perPage, perPage, rightPageX, bodyTop, pageWidth);
        bodyFont.getData().setScale(baseScaleX, baseScaleY);
    }

    private void drawAchievementPages(SpriteBatch batch, float bookX, float bookY, float bookWidth,
                                      float leftPageX, float rightPageX,
                                      float pageTop, float pageBottom, float pageWidth) {
        Array<Achievements.Achievement> list = Achievements.getAll();
        int totalSpreads = Math.max(1, (int) Math.ceil(list.size / (float) ACHIEVEMENTS_PER_SPREAD));
        if (achievementSpread >= totalSpreads) {
            achievementSpread = totalSpreads - 1;
        }

        int unlockedCount = 0;
        for (int i = 0; i < list.size; i++) {
            if (list.get(i).unlocked) unlockedCount++;
        }

        layout.setText(titleFont, "Achievements", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float bodyTop = pageTop - layout.height - 14f;

        bodyFont.getData().setScale(baseScaleX * 0.8f, baseScaleY * 0.8f);
        layout.setText(bodyFont, unlockedCount + " of " + list.size + " done", INK_FADED, pageWidth, Align.center, true);
        bodyFont.draw(batch, layout, rightPageX, pageTop - 4f);

        int spreadStart = achievementSpread * ACHIEVEMENTS_PER_SPREAD;
        int leftEnd = Math.min(spreadStart + ACHIEVEMENTS_PER_PAGE, list.size);
        int rightEnd = Math.min(leftEnd + ACHIEVEMENTS_PER_PAGE, list.size);

        drawAchievementList(batch, list, spreadStart, leftEnd, leftPageX, bodyTop, pageWidth);
        drawAchievementList(batch, list, leftEnd, rightEnd, rightPageX, bodyTop, pageWidth);

        bodyFont.getData().setScale(baseScaleX, baseScaleY);
        float footerY = bookY - 14f;
        float btnWidth = 48f;
        float btnHeight = 32f;

        prevPageBounds.set(bookX + bookWidth / 2f - 100f, footerY - btnHeight, btnWidth, btnHeight);
        nextPageBounds.set(bookX + bookWidth / 2f + 52f, footerY - btnHeight, btnWidth, btnHeight);

        if (totalSpreads > 1) {
            Color prevColor = achievementSpread > 0 ? Color.WHITE : Color.GRAY;
            Color nextColor = achievementSpread < totalSpreads - 1 ? Color.WHITE : Color.GRAY;

            layout.setText(bodyFont, "<", prevColor, btnWidth, Align.center, false);
            bodyFont.draw(batch, layout, prevPageBounds.x, footerY);

            String pageText = (achievementSpread + 1) + " / " + totalSpreads;
            layout.setText(bodyFont, pageText, Color.WHITE, 100f, Align.center, false);
            bodyFont.draw(batch, layout, bookX + (bookWidth - 100f) / 2f, footerY);

            layout.setText(bodyFont, ">", nextColor, btnWidth, Align.center, false);
            bodyFont.draw(batch, layout, nextPageBounds.x, footerY);
        }
    }

    private void drawAchievementList(SpriteBatch batch, Array<Achievements.Achievement> list,
                                     int start, int end, float pageX, float topY, float pageWidth) {
        float y = topY;

        for (int i = start; i < end; i++) {
            Achievements.Achievement a = list.get(i);
            Color color = a.unlocked ? INK : INK_FADED;
            String mark = a.unlocked ? "[X] " : "[ ] ";

            // Title line
            bodyFont.getData().setScale(baseScaleX * 0.85f, baseScaleY * 0.85f);
            layout.setText(bodyFont, mark + a.title, color, pageWidth, Align.left, true);
            bodyFont.draw(batch, layout, pageX, y);
            y -= layout.height + 8f; // extra gap below title

            // Description line (slightly smaller so it fits cleanly on one line)
            String detail = a.description + " (" + a.current + "/" + a.goal + ")";
            bodyFont.getData().setScale(baseScaleX * 0.62f, baseScaleY * 0.62f);
            layout.setText(bodyFont, detail, color, pageWidth - 10f, Align.left, true);
            bodyFont.draw(batch, layout, pageX + 10f, y);
            y -= layout.height + 10f; // extra gap above divider

            // Thin hand-ruled ink divider between entries
            if (i < end - 1) {
                drawRect(batch, pageX, y, pageWidth, 1f, INK_FADED);
                y -= 14f; // extra gap below divider
            }
        }

        batch.setColor(Color.WHITE);
        bodyFont.getData().setScale(baseScaleX, baseScaleY);
    }
    private void drawRect(SpriteBatch batch, float x, float y, float w, float h, Color color) {
        batch.setColor(color);
        batch.draw(whitePixel, x, y, w, h);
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
        whitePixel.dispose();
    }
}