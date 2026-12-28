package io.github.goldengoose.spells;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.lighting.GameLighting;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.RenderLayer;

// New code
/**
 * one end of a portal from the portal spell. grows open, swirls about, then shrinks shut once u place
 * a new one of the same colour. PortalManager does the actual pairing + teleporting
 */
public class Portal extends Entity {
    public enum Colour { BLUE, ORANGE }

    private enum State { OPENING, OPEN, CLOSING }

    private static final int FRAME_SIZE = 48;
    private static final float GROW_FRAME_TIME = 0.07f;
    private static final float SHIMMER_FRAME_TIME = 0.12f;
    private static final float GROW_DURATION = GROW_FRAME_TIME * 6;
    private static final float RADIUS = 24f;
    // how far in from the edge of the sprite ur feet have to be to count as standing on it
    private static final float TOUCH_INSET = 10f;

    private static final Color BLUE_LIGHT = new Color(0.3f, 0.55f, 1f, 1f);
    private static final Color ORANGE_LIGHT = new Color(1f, 0.55f, 0.15f, 1f);

    private final Colour colour;
    private final String areaName;
    private final Animation<TextureRegion> grow;
    private final Animation<TextureRegion> shimmer;

    private State state = State.OPENING;
    private float stateTime = 0f;
    private float age = 0f;

    public Portal(Colour colour, Vector2 centre, Texture texture, String areaName) {
        this.colour = colour;
        this.areaName = areaName;
        this.texture = texture;
        this.position.set(centre.x - RADIUS, centre.y - RADIUS);

        Animation<TextureRegion>[] rows = Utilities.createAnimations(texture, GROW_FRAME_TIME, FRAME_SIZE);
        grow = rows[0];
        shimmer = rows[1];
        grow.setPlayMode(Animation.PlayMode.NORMAL);
        shimmer.setFrameDuration(SHIMMER_FRAME_TIME);
    }

    @Override
    public void update(float deltaTime) {
        stateTime += deltaTime;
        age += deltaTime;

        if (state == State.OPENING && stateTime >= GROW_DURATION) {
            state = State.OPEN;
            stateTime = 0f;
        }
    }

    /** starts shrinking shut, carries on from however open it already was */
    public void close() {
        if (state == State.CLOSING) return;
        stateTime = state == State.OPENING ? GROW_DURATION - stateTime : 0f;
        state = State.CLOSING;
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame;
        if (state == State.OPENING) {
            frame = grow.getKeyFrame(stateTime);
        } else if (state == State.CLOSING) {
            frame = grow.getKeyFrame(Math.max(GROW_DURATION - stateTime, 0f));
        } else {
            frame = shimmer.getKeyFrame(stateTime);
        }
        batch.draw(frame, position.x, position.y, FRAME_SIZE, FRAME_SIZE);
    }

    private final Vector2 centre = new Vector2();
    @Override
    public void emitLight(GameLighting lighting) {
        float size = MathUtils.clamp(getOpenness(), 0f, 1f);
        float pulse = 1f + 0.15f * MathUtils.sin(age / SHIMMER_FRAME_TIME * MathUtils.PI2);

        getCentre(centre);
        lighting.addLight(centre.x, centre.y, RADIUS * size * 2.5f, colour == Colour.BLUE ? BLUE_LIGHT : ORANGE_LIGHT,
            0.9f * size * pulse);
    }

    private float getOpenness() {
        switch (state) {
            case OPENING: return stateTime / GROW_DURATION;
            case CLOSING: return 1f - stateTime / GROW_DURATION;
            default: return 1f;
        }
    }

    /** the bit of the portal ur feet need to be on to use it */
    public Rectangle getTouchArea(Rectangle out) {
        return out.set(position.x + TOUCH_INSET, position.y + TOUCH_INSET,
            FRAME_SIZE - TOUCH_INSET * 2, FRAME_SIZE - TOUCH_INSET * 2);
    }

    @Override
    public float getWidth() {
        return RADIUS * 2;
    }

    @Override
    public float getHeight() {
        return RADIUS * 2;
    }

    @Override
    public int getRenderLayer() {
        return RenderLayer.GROUND;
    }

    @Override
    public boolean isExpired() {
        return state == State.CLOSING && stateTime >= GROW_DURATION;
    }

    public boolean isOpen() {
        return state == State.OPEN;
    }

    public Colour getColour() {
        return colour;
    }

    public String getAreaName() {
        return areaName;
    }
}
