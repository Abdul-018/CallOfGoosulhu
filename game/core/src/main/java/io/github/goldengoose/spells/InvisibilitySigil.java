package io.github.goldengoose.spells;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.lighting.GameLighting;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.RenderLayer;

// New code
/**
 * the purple circle left on the floor when u go invisible. grows, shimmers for a sec then fades out
 */
public class InvisibilitySigil extends Entity {
    private static final int FRAME_SIZE = 48;
    private static final float RADIUS = 24f;
    private static final float GROW_FRAME_TIME = 0.07f;
    private static final float SHIMMER_FRAME_TIME = 0.12f;
    private static final float GROW_DURATION = GROW_FRAME_TIME * 6;
    private static final float FADE_START = 1f;
    private static final float LIFETIME = FADE_START + GROW_DURATION;
    private static final Color LIGHT_COLOUR = new Color(0.6f, 0.4f, 1f, 1f);

    private final Animation<TextureRegion> grow;
    private final Animation<TextureRegion> shimmer;
    private float age = 0f;

    public InvisibilitySigil(float centreX, float centreY, Texture texture) {
        this.texture = texture;
        this.position.set(centreX - RADIUS, centreY - RADIUS);

        Animation<TextureRegion>[] rows = Utilities.createAnimations(texture, GROW_FRAME_TIME, FRAME_SIZE);
        grow = rows[0];
        shimmer = rows[1];
        grow.setPlayMode(Animation.PlayMode.NORMAL);
        shimmer.setFrameDuration(SHIMMER_FRAME_TIME);
    }

    @Override
    public void update(float deltaTime) {
        age += deltaTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame;
        float alpha = 1f;

        if (age < GROW_DURATION) {
            frame = grow.getKeyFrame(age);
        } else if (age < FADE_START) {
            frame = shimmer.getKeyFrame(age - GROW_DURATION);
        } else {
            // grow anim backwards while it fades
            float left = Math.max(LIFETIME - age, 0f);
            frame = grow.getKeyFrame(left);
            alpha = left / GROW_DURATION;
        }

        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(frame, position.x, position.y, FRAME_SIZE, FRAME_SIZE);
        batch.setColor(Color.WHITE);
    }

    private final Vector2 centre = new Vector2();
    @Override
    public void emitLight(GameLighting lighting) {
        float size = MathUtils.clamp(Math.min(age, LIFETIME - age) / GROW_DURATION, 0f, 1f);

        getCentre(centre);
        lighting.addLight(centre.x, centre.y, RADIUS * size * 2.5f, LIGHT_COLOUR, 0.9f * size);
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
        return age >= LIFETIME;
    }
}
