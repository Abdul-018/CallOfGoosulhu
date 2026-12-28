package io.github.goldengoose.spells;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.GameSession;
/**
 * UR_START_TOME: The player receives a spellbook with 5 (2 for A1) starting spells as the initial starting items. <br>
 * UR_COUNTERS, FR_COUNTERS: Keeps track of the number of spells <br>
 * FR_INVENTORY: "Used to store, select, use and pick up items (spells) in-game" <br>
 */
public class SpellTome {
    private static final float REFERENCE_WIDTH = 800f;
    private static final float SCALE_X = 2f;
    private static final float SCALE_Y = 1.5f;
    private static final float PADDING = 20f;
    private static final float ICON_OFFSET_X = 11f;
    private static final float ICON_OFFSET_Y = 19f;

    private static final float BAR_OFFSET_RIGHT = 100f;
    private static final float BAR_OFFSET_Y = 57f;
    private static final float BAR_SIZE = 60f;

    // Radial wheel layout dimensions (scaled relative to REFERENCE_WIDTH)
    private static final float WHEEL_INNER_RADIUS = 52f;
    private static final float WHEEL_OUTER_RADIUS = 142f;
    private static final float WHEEL_ICON_RADIUS = 97f;
    private static final float WHEEL_ICON_SIZE = 36f;
    // Angular gap in degrees between adjacent spell slices
    private static final float WHEEL_SLICE_GAP = 6.5f;
    // Thickness of the golden-bronze trim and cyan hover selection border
    private static final float WHEEL_BORDER_THICKNESS = 2.5f;
     

    private Texture texture;
    private Texture defaultTexture;
    private final List<Spell> spells = new ArrayList<>();
    private int selectedSpell = 0;

    // THIS IS REQUIRED FOR ASSESSMENT 1, Items used counter: UR_COUNTER
    private int spellsUsedCounter;
    private String hoveredSpellName;
    private Color hoveredSpellColor = Color.WHITE;
    private GameSession session;
    private boolean visible = true;
    private boolean wheelOpen = false;
    private int hoveredWheelIndex = -1;
    float noSpellTime = 0f;
    private final Vector2 touchPos = new Vector2();

    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    


    public SpellTome(Texture texture, GameSession sessionInput) {
        this.texture = texture;
        session = sessionInput;
        defaultTexture = session.getAssets().getTexture(Assets.SPELL_TOME);
    }

    public void setVisible(boolean visible) {
        this.visible = visible;

        //Added a new radial spell wheel which was inspired by elden rig
        //Lets the player quickly choose which spell to use by holding tab

        // Making sure that the radial wheel closes if the tome HUD is hidden
        if (!visible) {
            wheelOpen = false;
        }
    }

    /**
     * @return true if the radial spell selection wheel is currently open
     */
    public boolean isWheelOpen() {
        return wheelOpen;
    }

    /**
     * Calculates which slice of the wheel the mouse cursor is hovering over.
     * @param hud the HUD viewport used to unproject screen coordinates
     */
    private void updateWheelHover(Viewport hud) {
        hoveredSpellName = "";
        

        if (!wheelOpen || spells.isEmpty()) {
            hoveredWheelIndex = -1;
            return;
        }

        // Convert screen space mouse coordinates to HUD world coordinates
        touchPos.set(Gdx.input.getX(), Gdx.input.getY());
        hud.unproject(touchPos);

        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float dx = touchPos.x - centerX;
        float dy = touchPos.y - centerY;
        float dist = (float) Math.hypot(dx, dy);

        // Ignore selection if the cursor is inside the central dead zone
        float scale = hud.getWorldWidth() / REFERENCE_WIDTH;
        if (dist < WHEEL_INNER_RADIUS * scale * 0.6f) {
            hoveredWheelIndex = -1;
            return;
        }

        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        if (angle < 0) angle += 360f;

        float sliceAngle = 360f / spells.size();
        float shiftedAngle = (angle - 90f + sliceAngle / 2f + 360f) % 360f;
        int clockwiseIndex = (int) (shiftedAngle / sliceAngle);
        hoveredWheelIndex = (spells.size() - clockwiseIndex) % spells.size();
    }

    public void drawShapes(ShapeRenderer shapes, Viewport hud) {
        if (!visible) return;

        Spell currentSpell = getSelectedSpell();
        if (currentSpell == null) return;

        float screenWidth = hud.getWorldWidth();
        float scale = screenWidth / REFERENCE_WIDTH;

        float barX = screenWidth - BAR_OFFSET_RIGHT * scale;
        float barY = BAR_OFFSET_Y * scale;
        float barSize = BAR_SIZE * scale;

        shapes.setColor(0f, 0f, 0f, 0.5f);
        shapes.rect(barX, barY, barSize, barSize);

        float cooldownPercent = currentSpell.getCooldownPercent();
        if (cooldownPercent > 0f) {
            shapes.setColor(1f, 0f, 0f, 1f);
            shapes.rect(barX, barY, barSize, barSize * cooldownPercent);
        }

        // Update cursor hover state and render the radial wheel slices when open
        if (wheelOpen && !spells.isEmpty()) {
            updateWheelHover(hud);
            drawWheelShapes(shapes, hud, scale);
        }
    }

    /**
     * Draws the spell wheel with spaced wedges and a bronze trim,
     * a bright cyan border on the hovered slice and a shrinking translucent grey cooldown overlay.
     * @param shapes active filled ShapeRenderer
     * @param hud HUD viewport
     * @param scale responsive UI scale factor
     */
    private void drawWheelShapes(ShapeRenderer shapes, Viewport hud, float scale) {
        // Enable alpha blending for translucent wheel slices
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float outerR = WHEEL_OUTER_RADIUS * scale;
        float innerR = WHEEL_INNER_RADIUS * scale;
        float border = WHEEL_BORDER_THICKNESS * scale;

        int count = spells.size();
        float sliceAngle = 360f / count;
        float gap = (count > 1) ? Math.min(WHEEL_SLICE_GAP, sliceAngle * 0.25f) : 0f;

        // Draw outer backing ring with thin gold border
        shapes.setColor(0.55f, 0.48f, 0.34f, 0.45f);
        shapes.circle(centerX, centerY, outerR + border * 1.4f, 48);
        shapes.setColor(0.06f, 0.06f, 0.07f, 0.65f);
        shapes.circle(centerX, centerY, outerR + border * 0.6f, 48);

        for (int i = 0; i < count; i++) {
            float centerAngle = 90f - i * sliceAngle;
            float startAngle = centerAngle - sliceAngle / 2f + gap / 2f;
            float sweep = Math.max(1f, sliceAngle - gap);
            float cd = spells.get(i).getCooldownPercent();

            // Draw slice border
            if (i == hoveredWheelIndex) {
                shapes.setColor(0.55f, 0.92f, 0.98f, 0.95f);
                hoveredSpellName = spells.get(hoveredWheelIndex).getName().toUpperCase();
                hoveredSpellColor = spells.get(hoveredWheelIndex).getColor();
            } else if (i == selectedSpell) {
                shapes.setColor(0.72f, 0.62f, 0.40f, 0.75f);
            } else {
                shapes.setColor(0.45f, 0.40f, 0.30f, 0.55f);
            }
            shapes.arc(centerX, centerY, outerR, startAngle, sweep, 28);

            // dark interior wedge inset to leave a clean border outline
            float insetAngleDeg = (border / outerR) * MathUtils.radiansToDegrees;
            float innerSweep = Math.max(1f, sweep - insetAngleDeg * 2f);
            float innerStart = startAngle + insetAngleDeg;
            float innerOuterR = outerR - border;

            if (i == hoveredWheelIndex && cd <= 0f) {
                shapes.setColor(0.14f, 0.17f, 0.19f, 0.90f);
            } else {
                shapes.setColor(0.09f, 0.09f, 0.10f, 0.88f);
            }
            shapes.arc(centerX, centerY, innerOuterR, innerStart, innerSweep, 28);

            // Draw a translucent grey overlay that decreases in diameter as cooldown finishes
            if (cd > 0f) {
                float cdRadius = innerR + (innerOuterR - innerR) * cd;
                shapes.setColor(0.32f, 0.32f, 0.35f, 0.45f);
                shapes.arc(centerX, centerY, cdRadius, innerStart, innerSweep, 28);
            }
        }

        // Draw the central hub with a double ring
        shapes.setColor(0.55f, 0.48f, 0.34f, 0.65f);
        shapes.circle(centerX, centerY, innerR, 40);
        shapes.setColor(0.07f, 0.07f, 0.08f, 0.95f);
        shapes.circle(centerX, centerY, innerR - border * 0.8f, 40);
        shapes.setColor(0.45f, 0.40f, 0.30f, 0.45f);
        shapes.circle(centerX, centerY, innerR - border * 2.2f, 40);
        shapes.setColor(0.07f, 0.07f, 0.08f, 0.95f);
        shapes.circle(centerX, centerY, innerR - border * 2.8f, 40);
    }

    public void drawSprites(SpriteBatch batch, Viewport hud) {
        if (!visible) return;

        float screenWidth = hud.getWorldWidth();
        float scale = screenWidth / REFERENCE_WIDTH;

        float width = texture.getWidth() * scale * SCALE_X;
        float height = texture.getHeight() * scale * SCALE_Y;
        float x = screenWidth - width - PADDING * scale;
        float y = PADDING * scale;

        batch.draw(texture, x, y, width, height);

        Spell currentSpell = getSelectedSpell();
        if (currentSpell != null && currentSpell.getTexture() != null) {
            Texture spellTexture = currentSpell.getTexture();
            batch.draw(
                spellTexture,
                x + ICON_OFFSET_X * scale * SCALE_X,
                y + ICON_OFFSET_Y * scale * SCALE_Y,
                spellTexture.getWidth() * scale * SCALE_X,
                spellTexture.getHeight() * scale * SCALE_Y
            );
        }

        // Draw spell icons around the wheel when open
        if (wheelOpen && !spells.isEmpty()) {
            drawWheelSprites(batch, hud, scale);
        }
    }

    /**
     * Draws each unlocked spells icon positioned at the center of its wheel slice
     * @param batch active SpriteBatch
     * @param hud HUD viewport
     * @param scale responsive UI scale factor
     */
    private void drawWheelSprites(SpriteBatch batch, Viewport hud, float scale) {
        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float iconOrbit = WHEEL_ICON_RADIUS * scale;
        int count = spells.size();
        float sliceAngle = 360f / count;


        bodyFont.setColor(hoveredSpellColor);  
        
        GlyphLayout layout = new GlyphLayout();
        layout.setText(bodyFont, hoveredSpellName);

        bodyFont.draw(
          batch,
          hoveredSpellName,
          centerX - layout.width /2f,
          centerY + layout.height /2f  
        );    

        


        for (int i = 0; i < count; i++) {
            Spell spell = spells.get(i);
            Texture icon = spell.getTexture();
            if (icon == null) continue;

            float angleDeg = 90f - i * sliceAngle;
            float angleRad = angleDeg * MathUtils.degreesToRadians;

            // Slightly enlarge the icon currently hovered by the cursor
            float boost = (i == hoveredWheelIndex) ? 1.15f : 1.0f;
            float size = WHEEL_ICON_SIZE * scale * boost;

            float iconX = centerX + MathUtils.cos(angleRad) * iconOrbit - size / 2f;
            float iconY = centerY + MathUtils.sin(angleRad) * iconOrbit - size / 2f;

            // Dim the spell icon while on cooldown
            if (spell.getCooldownPercent() > 0f) {
                batch.setColor(0.55f, 0.55f, 0.55f, 0.85f);
            } else {
                batch.setColor(Color.WHITE);
            }

            batch.draw(icon, iconX, iconY, size, size);
        }
        // Reset batch tint so subsequent UI sprites render normally
        batch.setColor(Color.WHITE);
    }

    public void addNoSpellTime(float inpt){
        if (noSpellTime <= 0){
            noSpellTime = inpt;
        }else{
            noSpellTime += inpt;
        }
        this.texture = session.getAssets().getTexture(Assets.SPELL_TOME_LOCKED);
    }

    /**
     * Activates the currently selected spell
     * @param worldPos world position where the spell should be cast
     * @return true if spell activated
     */
    public boolean activateSelectedSpell(Vector2 worldPos) {
        // Prevent casting spells into the world while selecting from the radial wheel
        if (wheelOpen) return false;

        Spell spell = getSelectedSpell();

        if (spell == null) return false;

        boolean casted = spell.activate(worldPos);
        if (casted) {
            spellsUsedCounter++;
            //System.out.println(spellsUsedCounter);
        }
        return casted;
    }

    /**
     * Returns the currently selected spell
     * @return the currently selected spell
     */
    public Spell getSelectedSpell() {
        if (spells.isEmpty() || selectedSpell < 0 ||
            selectedSpell >= spells.size()) {
            return null;
        }

        return spells.get(selectedSpell);
    }

    /**
     * Changes the currently selected spell
     * @param i the ID of the spell to choose i.e. the order
     * @return true if spell change happened false if there was no spell at that id
     */
    public boolean selectSpell(int i) {
        if (spells.isEmpty()) return false;
        if (i >= spells.size() || i < 0 || spells.get(i) == null) return false;

        selectedSpell = i;
        return true;
    }

    public int getSpellCount(){
        return spells.size();
    }

    public boolean addSpell(Spell spell) {
        if (spells.contains(spell)) return false;
        spells.add(spell);
        return true;
    }

    public void update(float deltaTime) {
        if (noSpellTime <= 0){
            for (Spell spell : spells) {
                spell.reduceCooldown(deltaTime);
                texture = defaultTexture;
            }
        }else{noSpellTime-=deltaTime;}
    }

    public void resetSpellCooldowns(){
        for (Spell spell : spells) {
            spell.setCooldownPercent(1f);
        }
    }

    public float getPixel(Viewport hud) {
        return hud.getWorldWidth() / REFERENCE_WIDTH * SCALE_X;
    }

    public float getTop(Viewport hud) {
        float scale = hud.getWorldWidth() / REFERENCE_WIDTH;
        return PADDING * scale + texture.getHeight() * scale * SCALE_Y;
    }

    public float getLeft(Viewport hud) {
        return getRight(hud) - texture.getWidth() * getPixel(hud);
    }

    public float getRight(Viewport hud) {
        float scale = hud.getWorldWidth() / REFERENCE_WIDTH;
        return hud.getWorldWidth() - PADDING * scale;
    }

    public InputAdapter getInputProcessor() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (!visible || spells.isEmpty()) return false;

                // Open the wheel while tab is held down
                if (keycode == Input.Keys.TAB) {
                    wheelOpen = true;
                    return true;
                }

                if (keycode == Input.Keys.UP || keycode == Input.Keys.DOWN) {
                    // up/down picks the portal colour, only if portal is the one selected
                    if (!(getSelectedSpell() instanceof PortalSpell portal)) return false;
                    if (visible) portal.setColour(keycode == Input.Keys.UP ? Portal.Colour.BLUE : Portal.Colour.ORANGE);
                    return true;
                }

                return false;
            }

            @Override
            public boolean keyUp(int keycode) {
                // Equip the hovered spell and close the wheel when tab is released
                if (keycode == Input.Keys.TAB && wheelOpen) {
                    if (hoveredWheelIndex >= 0) {
                        selectSpell(hoveredWheelIndex);
                    }
                    wheelOpen = false;
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (!visible || spells.isEmpty()) return false;

                // Allow opening the wheel with the middle mouse button
                if (button == Input.Buttons.MIDDLE) {
                    wheelOpen = true;
                    return true;
                }

                // Confirm selection and close the wheel on leftclick while open
                if (wheelOpen && button == Input.Buttons.LEFT) {
                    if (hoveredWheelIndex >= 0) {
                        selectSpell(hoveredWheelIndex);
                    }
                    wheelOpen = false;
                    return true;
                }

                return false;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                // Equip the hovered spell and close the wheel when middle mouse is released
                if (button == Input.Buttons.MIDDLE && wheelOpen) {
                    if (hoveredWheelIndex >= 0) {
                        selectSpell(hoveredWheelIndex);
                    }
                    wheelOpen = false;
                    return true;
                }
                return false;
            }
        };
    }


}