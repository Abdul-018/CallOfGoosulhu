package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.items.Item;
import io.github.goldengoose.spells.SpellTome;
import io.github.goldengoose.world.KeyState;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Score;

/** Hourglass timer, patience ring and vignette. (UR_GAME_TIMER, UR_PATIENCE) */
public class Hud implements Disposable {

    // New code
    // red vignette that pulses in from the edges when ur losing patience. mess with these if it looks off,
    // i spent ages tweeking them and still not 100% sure lol
    private static final Color DAMAGE_COLOUR = new Color(0.8f, 0f, 0f, 1f);
    private static final float DAMAGE_MAX_STRENGTH = 0.6f;   // how strong it gets at its worst, 0-1 (1 is fully red, dont)
    private static final float DAMAGE_FADE_SPEED = 2.5f;     // how fast it fades in and out
    private static final float DAMAGE_PULSE_SPEED = 5f;



    static final float HUD_SCALE = 225f;
    private static final float SPEND_COUNTDOWN_SECONDS = 0.35f;
    private static final float SPEND_RECEIPT_SECONDS = 1f;
    private static final float RECEIPT_SINK_START = 0.8f;
    private static final Color SPEND_CORAL = Color.valueOf("FF887F");
    private static final Color RECEIPT_INK = Color.valueOf("100D12");
    private static final Color RECEIPT_WOOD = Color.valueOf("76513A");
    private static final Color RECEIPT_FILL = Color.valueOf("20171A");
    private final GlyphLayout receiptLayout = new GlyphLayout();

    private final float totalSeconds;
    private final Hourglass hourglass;
    private final PatienceRing ring;
    private final KeyCard keyCard;
    private final Texture[] vignettes;
    private final Texture damageVignette;
    private final InventoryUi inventoryUi;
    private final ShopPopup shopPopup;
    private float secondsLeft, patience = 1f, clock;
    private boolean draining;
    private float damageStrength;
    private final Texture coffeeTexture;
    private final Texture whitePixel;


    public Hud(Assets assets, float totalSeconds) {
        this.totalSeconds = totalSeconds;
        secondsLeft = totalSeconds;
        hourglass = new Hourglass(assets);
        ring = new PatienceRing(assets);
        keyCard = new KeyCard(assets);
        vignettes = new Texture[] {
            assets.getTexture(Assets.VIGNETTE_0), assets.getTexture(Assets.VIGNETTE_1), assets.getTexture(Assets.VIGNETTE_2) };
        damageVignette = makeDamageVignette();
        inventoryUi = new InventoryUi(assets);
        shopPopup = new ShopPopup(assets);
        coffeeTexture = assets.getTexture(Assets.COFFEE);
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();
    }

    /** Call every frame while the game isn't paused. (FR_TIMER_COUNTDOWN) */
    public void update(float delta, float secondsLeft) {
        this.secondsLeft = secondsLeft;
        clock += delta;
        hourglass.update(delta, 1f - secondsLeft / totalSeconds);
        ring.update(delta, patience);

        // gets stronger the lower ur patience is and fades back out once ur safe
        // (draining = patience went down since last frame)
        float target = draining ? DAMAGE_MAX_STRENGTH * (0.35f + 0.65f * (1f - patience)) : 0f;
        damageStrength = MathUtils.lerp(damageStrength, target, Math.min(1f, DAMAGE_FADE_SPEED * delta));
    }

    /** 1 is calm, 0 is out of patience (FR_PATIENCE) */
    public void updatePatience(float patience) {
        patience = MathUtils.clamp(patience, 0f, 1f);
        draining = patience < this.patience;
        this.patience = patience;
    }

    /** Draws the whole HUD on top of the game. (UR_GAME_TIMER, UR_PATIENCE) */
    public void draw(SpriteBatch batch, Viewport viewport, BitmapFont font, SpellTome tome, KeyState keyState, Inventory inventory, Player player) {
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float pixel = Math.max(2, Math.round(height / HUD_SCALE));
        float margin = 3 * pixel;

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawVignettes(batch, width, height);

        float glassY = height - margin - Hourglass.HEIGHT * pixel;
        hourglass.draw(batch, margin, glassY, pixel);

        for (int x = 0; x < Inventory.SIZE; x++) {
            boolean selected = (x == Inventory.currentItemIndex);
            Item item = (inventory != null) ? inventory.getItemAt(x) : null;
            inventoryUi.drawSlot(batch, (x * 180), 23, pixel, selected, item, x);
        }

        Item focused = Item.getFocusedItem();
        if (focused != null) {
            float slotsRight = 2 * 180 + InventoryUi.WIDTH * pixel;
            float gap = 8 * pixel;
            shopPopup.draw(batch, font, inventoryUi, focused, inventory, pixel, slotsRight + gap,
                tome.getLeft(viewport) - gap, 23, InventoryUi.HEIGHT * pixel + 50, clock);
        }
        if (inventory != null && inventory.isLocked()) {
            font.setColor(1f, 0.3f, 0.3f, 1f);
            font.draw(batch, "INVENTORY LOCKED " + MathUtils.ceil(inventory.getLockTimeLeft()) + "s", 12f, 23f + InventoryUi.HEIGHT * pixel + 62f);
            font.setColor(Color.WHITE);
        }

        if (player != null && player.hasSpeedBoost()) {
            drawSpeedBoostTimer(batch, font, pixel, player);
        }

        if (player != null && player.isHidden()) {
            font.setColor(0.5f, 1f, 0.5f, 1f);
            // sits above the speed boost bar so the two never overlap
            float hiddenY = 23f + (InventoryUi.HEIGHT + 14f) * pixel + 62f + font.getLineHeight();
            font.draw(batch, "HIDDEN IN TALL GRASS", 0, hiddenY, width, Align.center, false);
            font.setColor(Color.WHITE);
        }

        int seconds = MathUtils.ceil(secondsLeft);

        if (secondsLeft <= 29f) {
            float pulse = 0.6f + 0.4f * MathUtils.sin(clock * 6f);
            font.setColor(pulse, 0f, 0f, 1f);

        } else {
            font.setColor(Color.WHITE);
        }
        font.getData().setScale(2f);
        font.draw(batch, String.format("%d:%02d", seconds / 60, seconds % 60), margin, glassY - pixel, Hourglass.WIDTH * pixel, Align.center, false);
        font.setColor(Color.WHITE);
        float ringSize = PatienceRing.SIZE * pixel;
        ring.draw(batch, width - margin - ringSize, height - margin - ringSize, pixel);


        float scoreY = height - margin - pixel;
        float sinceSpend = Score.secondsSinceSpend();
        int shownScore = Score.get();
        boolean counting = sinceSpend < SPEND_COUNTDOWN_SECONDS;
        if (counting) {
            shownScore += Math.round(Score.getLastSpend() * (1f - sinceSpend / SPEND_COUNTDOWN_SECONDS));
            font.setColor(SPEND_CORAL);
        }
        font.draw(batch, "SCORE: " + shownScore, 0, scoreY, width - margin, Align.center, false);
        font.setColor(Color.WHITE);
        if (sinceSpend < SPEND_RECEIPT_SECONDS) {
            drawReceipt(batch, font, width - margin, scoreY - font.getLineHeight() - pixel, pixel, sinceSpend);
        }

        float cardPixel = tome.getPixel(viewport);
        float cardX = tome.getRight(viewport) - KeyCard.WIDTH * cardPixel;
        float cardY = tome.getTop(viewport) + 2 * cardPixel;   // 2 tome pixels of padding
        keyCard.draw(batch, keyState, cardX, cardY, cardPixel);

        batch.end();
    }

    private void drawReceipt(SpriteBatch batch, BitmapFont font, float spanWidth, float topY, float pixel, float seconds) {
        float fade = 1f;
        if (seconds > RECEIPT_SINK_START) {
            float t = (seconds - RECEIPT_SINK_START) / (SPEND_RECEIPT_SECONDS - RECEIPT_SINK_START);
            topY -= 6f * pixel * t;
            fade = 1f - t;
        }
        receiptLayout.setText(font, "-" + Score.getLastSpend() + " PAID",
            new Color(SPEND_CORAL.r, SPEND_CORAL.g, SPEND_CORAL.b, fade), 0, Align.left, false);
        float padX = 4f * pixel, padY = 2f * pixel;
        float w = receiptLayout.width + 2f * padX;
        float h = receiptLayout.height + 2f * padY;
        float x = Math.round(spanWidth / 2f - w / 2f);
        float y = Math.round(topY - h);

        batch.setColor(RECEIPT_INK.r, RECEIPT_INK.g, RECEIPT_INK.b, fade);
        batch.draw(whitePixel, x - pixel, y - pixel, w + 2f * pixel, h + 2f * pixel);
        batch.setColor(RECEIPT_WOOD.r, RECEIPT_WOOD.g, RECEIPT_WOOD.b, fade);
        batch.draw(whitePixel, x, y, w, h);
        batch.setColor(RECEIPT_FILL.r, RECEIPT_FILL.g, RECEIPT_FILL.b, fade);
        batch.draw(whitePixel, x + pixel, y + pixel, w - 2f * pixel, h - 2f * pixel);
        batch.setColor(Color.WHITE);
        font.draw(batch, receiptLayout, x + padX, y + h - padY);
    }

    private void drawSpeedBoostTimer(SpriteBatch batch, BitmapFont font, float pixel, Player player) {
        float percent = player.getSpeedBoostPercent();
        float timeLeft = player.getSpeedBoostTimer();

        // Positioned neatly just above the inventory bar on the bottom-left
        float startX = 12f;
        float startY = 23f + (InventoryUi.HEIGHT * pixel) + 62f;
        float iconSize = 14f * pixel;
        float barWidth = 54f * pixel;
        float barHeight = 6f * pixel;

        // Draw coffee mug icon
        batch.setColor(Color.WHITE);
        batch.draw(coffeeTexture, startX, startY, iconSize, iconSize);

        float barX = startX + iconSize + 4f * pixel;
        float barY = startY + (iconSize - barHeight) / 2f;

        // Dark background track + border
        batch.setColor(0.08f, 0.06f, 0.05f, 0.85f);
        batch.draw(whitePixel, barX - pixel, barY - pixel, barWidth + 2f * pixel, barHeight + 2f * pixel);

        // Shrinking warm amber/gold progress fill
        batch.setColor(0.95f, 0.68f, 0.18f, 1f);
        batch.draw(whitePixel, barX, barY, barWidth * percent, barHeight);
        batch.setColor(Color.WHITE);

        // Remaining seconds text next to the bar (e.g. "7.4s")
        font.setColor(1f, 0.9f, 0.6f, 1f);
        font.draw(batch, String.format("%.1fs", timeLeft), barX + barWidth + 4f * pixel, startY + iconSize * 0.82f);
        font.setColor(Color.WHITE);
    }

    private void drawVignettes(SpriteBatch batch, float width, float height) {
        float blink = 0.85f + 0.15f * MathUtils.sin(clock * 3f);
        batch.draw(vignettes[0], 0, 0, width, height);
        batch.setColor(1f, 1f, 1f, vignette(PatienceRing.CALM));
        batch.draw(vignettes[1], 0, 0, width, height);
        batch.setColor(1f, 1f, 1f, vignette(PatienceRing.UNEASY) * blink);
        batch.draw(vignettes[2], 0, 0, width, height);

        if (damageStrength > 0.01f) {
            float pulse = 0.75f + 0.25f * MathUtils.sin(clock * DAMAGE_PULSE_SPEED);
            batch.setColor(DAMAGE_COLOUR.r, DAMAGE_COLOUR.g, DAMAGE_COLOUR.b, damageStrength * pulse);
            batch.draw(damageVignette, 0, 0, width, height);
        }
        batch.setColor(Color.WHITE);
    }

    // makes the vignette texture in code so we dont need another png. its white, see-through in the middle
    // and solid round the edges, then gets tinted red when its drawn. the maths for the fade is a bit janky but it works
    private static Texture makeDamageVignette() {
        int size = 128;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                float nx = (x + 0.5f) / size * 2f - 1f;
                float ny = (y + 0.5f) / size * 2f - 1f;
                float edge = MathUtils.clamp(((float) Math.sqrt(nx * nx + ny * ny) - 0.45f) / 0.55f, 0f, 1f);
                pixmap.setColor(1f, 1f, 1f, edge * edge);
                pixmap.drawPixel(x, y);
            }
        }
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return texture;
    }

    private float vignette(float level) {
        return MathUtils.clamp((level - patience) / 0.3f, 0f, 1f);
    }

    @Override
    public void dispose() {
        hourglass.dispose();
        ring.dispose();
        damageVignette.dispose();
        whitePixel.dispose();
    }
}
