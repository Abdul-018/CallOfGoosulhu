package io.github.goldengoose.spells;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Logger;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.List;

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

    private static final float WHEEL_INNER_RADIUS = 45f;
    private static final float WHEEL_OUTER_RADIUS = 135f;
    private static final float WHEEL_ICON_RADIUS = 90f;
    private static final float WHEEL_ICON_SIZE = 36f;

    private final Texture texture;
    private final List<Spell> spells = new ArrayList<>();
    private int selectedSpell = 0;

    // THIS IS REQUIRED FOR ASSESSMENT 1, Items used counter: UR_COUNTER
    private int spellsUsedCounter;

    private boolean visible = true;
    private boolean wheelOpen = false;
    private int hoveredWheelIndex = -1;
    private final Vector2 touchPos = new Vector2();

    public SpellTome(Texture texture) {
        this.texture = texture;

    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (!visible) {
            wheelOpen = false;
        }
    }

    public boolean isWheelOpen() {
        return wheelOpen;
    }

    private void updateWheelHover(Viewport hud) {
        if (!wheelOpen || spells.isEmpty()) {
            hoveredWheelIndex = -1;
            return;
        }

        touchPos.set(Gdx.input.getX(), Gdx.input.getY());
        hud.unproject(touchPos);

        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float dx = touchPos.x - centerX;
        float dy = touchPos.y - centerY;
        float dist = (float) Math.hypot(dx, dy);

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

        if (wheelOpen && !spells.isEmpty()) {
            updateWheelHover(hud);
            drawWheelShapes(shapes, hud, scale);
        }
    }

    private void drawWheelShapes(ShapeRenderer shapes, Viewport hud, float scale) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float outerR = WHEEL_OUTER_RADIUS * scale;
        float innerR = WHEEL_INNER_RADIUS * scale;

        int count = spells.size();
        float sliceAngle = 360f / count;

        for (int i = 0; i < count; i++) {
            float centerAngle = 90f - i * sliceAngle;
            float startAngle = centerAngle - sliceAngle / 2f;
            float sweep = Math.max(1f, sliceAngle - 2.5f);

            if (i == hoveredWheelIndex) {
                shapes.setColor(0.85f, 0.65f, 0.15f, 0.85f);
            } else if (i == selectedSpell) {
                shapes.setColor(0.25f, 0.35f, 0.55f, 0.80f);
            } else {
                shapes.setColor(0.10f, 0.10f, 0.14f, 0.75f);
            }

            shapes.arc(centerX, centerY, outerR, startAngle + 1.25f, sweep, 24);

            float cd = spells.get(i).getCooldownPercent();
            if (cd > 0f) {
                shapes.setColor(0.85f, 0.15f, 0.15f, 0.55f);
                shapes.arc(centerX, centerY, outerR * cd, startAngle + 1.25f, sweep, 24);
            }
        }

        shapes.setColor(0.08f, 0.08f, 0.10f, 0.92f);
        shapes.circle(centerX, centerY, innerR, 32);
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

        if (wheelOpen && !spells.isEmpty()) {
            drawWheelSprites(batch, hud, scale);
        }
    }

    private void drawWheelSprites(SpriteBatch batch, Viewport hud, float scale) {
        float centerX = hud.getWorldWidth() / 2f;
        float centerY = hud.getWorldHeight() / 2f;
        float iconOrbit = WHEEL_ICON_RADIUS * scale;
        int count = spells.size();
        float sliceAngle = 360f / count;

        for (int i = 0; i < count; i++) {
            Spell spell = spells.get(i);
            Texture icon = spell.getTexture();
            if (icon == null) continue;

            float angleDeg = 90f - i * sliceAngle;
            float angleRad = angleDeg * MathUtils.degreesToRadians;

            float boost = (i == hoveredWheelIndex) ? 1.2f : 1.0f;
            float size = WHEEL_ICON_SIZE * scale * boost;

            float iconX = centerX + MathUtils.cos(angleRad) * iconOrbit - size / 2f;
            float iconY = centerY + MathUtils.sin(angleRad) * iconOrbit - size / 2f;

            if (spell.getCooldownPercent() > 0f) {
                batch.setColor(0.5f, 0.5f, 0.5f, 0.85f);
            } else {
                batch.setColor(Color.WHITE);
            }

            batch.draw(icon, iconX, iconY, size, size);
        }
        batch.setColor(Color.WHITE);
    }

    /**
     * Activates the currently selected spell
     * @param worldPos world position where the spell should be cast
     * @return true if spell activated
     */
    public boolean activateSelectedSpell(Vector2 worldPos) {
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
     * @param i the "ID" of the spell to choose. ID is just the order
     * @return true if spell change happened, false if there was no spell at that id;
     */
    public boolean selectSpell(int i) {
        if (spells.isEmpty()) return false;
        if (i >= spells.size() || i < 0 || spells.get(i) == null) return false;

        selectedSpell = i;
        return true;
    }

    public boolean addSpell(Spell spell) {
        if (spells.contains(spell)) return false;
        spells.add(spell);
        return true;
    }

    public void update(float deltaTime) {
        for (Spell spell : spells) {
            spell.reduceCooldown(deltaTime);
        }
    }

    public float getPixel(Viewport hud) {
        return hud.getWorldWidth() / REFERENCE_WIDTH * SCALE_X;
    }

    public float getTop(Viewport hud) {
        float scale = hud.getWorldWidth() / REFERENCE_WIDTH;
        return PADDING * scale + texture.getHeight() * scale * SCALE_Y;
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

                if (keycode == Input.Keys.TAB) {
                    wheelOpen = true;
                    return true;
                }

                if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_9) {
                    int index = keycode - Input.Keys.NUM_1;
                    return selectSpell(index);
                }

                if (keycode == Input.Keys.RIGHT) {
                    selectSpell((selectedSpell + 1) % spells.size());
                    return true;
                } else if (keycode == Input.Keys.LEFT) {
                    selectSpell(
                        (selectedSpell - 1 + spells.size()) % spells.size()
                    );
                    return true;
                }

                return false;
            }

            @Override
            public boolean keyUp(int keycode) {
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

                if (button == Input.Buttons.MIDDLE) {
                    wheelOpen = true;
                    return true;
                }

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