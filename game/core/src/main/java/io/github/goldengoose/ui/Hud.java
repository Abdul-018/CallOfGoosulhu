package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.spells.SpellTome;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.KeyState;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.world.Score;

/** Hourglass timer, patience ring and vignette. (UR_GAME_TIMER, UR_PATIENCE) */
public class Hud implements Disposable {

    // red vignette that pulses in from the edges when ur losing patience. mess with these if it looks off,
    // i spent ages tweeking them and still not 100% sure lol
    private static final Color DAMAGE_COLOUR = new Color(0.8f, 0f, 0f, 1f);
    private static final float DAMAGE_MAX_STRENGTH = 0.6f;   // how strong it gets at its worst, 0-1 (1 is fully red, dont)
    private static final float DAMAGE_FADE_SPEED = 2.5f;     // how fast it fades in and out
    private static final float DAMAGE_PULSE_SPEED = 5f;

    private static final float HUD_SCALE = 225f;

    private final float totalSeconds;
    private final Hourglass hourglass;
    private final PatienceRing ring;
    private final KeyCard keyCard;
    private final Texture[] vignettes;
    private final Texture damageVignette;
    private final InventoryUi inventoryUi;
    private float secondsLeft, patience = 1f, clock;
    private boolean draining;
    private float damageStrength;

    private final DifficultyOverlay difficultyOverlay;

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
        
        difficultyOverlay = new DifficultyOverlay(assets);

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
    public void draw(SpriteBatch batch, Viewport viewport, BitmapFont font, SpellTome tome, KeyState keyState) {
        float width = viewport.getWorldWidth(), height = viewport.getWorldHeight();
        float pixel = Math.max(2, Math.round(height / HUD_SCALE));
        float margin = 3 * pixel;

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawVignettes(batch, width, height);

        float glassY = height - margin - Hourglass.HEIGHT * pixel;
        hourglass.draw(batch, margin, glassY, pixel);

        for (int x = 0; x<Inventory.SIZE;x++){
            if (x != Inventory.currentItemIndex){
                inventoryUi.draw(batch, (x*180), 23, pixel);
            }else{
                inventoryUi.drawSelected(batch, (x*180), 23, pixel);
            }
        }

        int seconds = MathUtils.ceil(secondsLeft);

        if (secondsLeft <= 29f) {
            float pulse = 0.6f + 0.4f * MathUtils.sin(clock * 6f);
            font.setColor(pulse, 0f, 0f, 1f);

        } else {
            font.setColor(Color.WHITE);
        }
        font.draw(batch, String.format("%d:%02d", seconds / 60, seconds % 60), margin, glassY - pixel, Hourglass.WIDTH * pixel, Align.center, false);
        font.setColor(Color.WHITE);
        float ringSize = PatienceRing.SIZE * pixel;
        ring.draw(batch, width - margin - ringSize, height - margin - ringSize, pixel);
        font.draw(batch, "Score: " + Score.get(), 0, height - margin - ringSize - pixel, width - margin, Align.right, false);

        float cardPixel = tome.getPixel(viewport);
        float cardX = tome.getRight(viewport) - KeyCard.WIDTH * cardPixel;
        float cardY = tome.getTop(viewport) + 2 * cardPixel;   // 2 tome pixels of padding
        keyCard.draw(batch, keyState, cardX, cardY, cardPixel);

        float iconSize = Hourglass.WIDTH * pixel;
        float iconY = glassY - pixel - font.getLineHeight() - margin - iconSize;
        if (GameSession.difficulty == GameSession.Difficulty.EASY){
            difficultyOverlay.drawEasy(batch, margin, iconY, iconSize);
        }else if (GameSession.difficulty == GameSession.Difficulty.MEDIUM){
            difficultyOverlay.drawMedium(batch, margin, iconY, iconSize);
        }else{
            difficultyOverlay.drawHard(batch, margin, iconY, iconSize);
        }



        batch.end();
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
    }
}
