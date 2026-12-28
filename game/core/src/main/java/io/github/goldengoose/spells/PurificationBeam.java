package io.github.goldengoose.spells;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.lighting.GameLighting;
import io.github.goldengoose.world.Entity;

// New code
// Beam for the purification spell
public class PurificationBeam extends Entity {
    private static final int FRAME_WIDTH = 48;
    private static final int FRAME_HEIGHT = 96;
    private static final float FRAME_TIME = 0.07f;
    private static final float FLASH_AT = FRAME_TIME * 3;
    private static final float LIGHT_RADIUS = 60f;
    private static final Color LIGHT_COLOUR = new Color(0.75f, 0.9f, 1f, 1f);

    private final Goose goose;
    private final Animation<TextureRegion> beam;
    private float age = 0f;
    private boolean purified = false;

    public PurificationBeam(Goose goose, Texture texture) {
        this.goose = goose;
        this.texture = texture;

        beam = new Animation<>(FRAME_TIME, TextureRegion.split(texture, FRAME_WIDTH, FRAME_HEIGHT)[0]);
        beam.setPlayMode(Animation.PlayMode.NORMAL);
        followGoose();
    }

    @Override
    public void update(float deltaTime) {
        age += deltaTime;
        followGoose();

        if (!purified && age >= FLASH_AT) {
            goose.purify();
            purified = true;
        }
    }

    private void followGoose() {
        position.set(goose.getPosition().x + goose.getWidth() / 2f - FRAME_WIDTH / 2f, goose.getPosition().y - 3f);
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(beam.getKeyFrame(age), position.x, position.y, FRAME_WIDTH, FRAME_HEIGHT);
    }

    @Override
    public void emitLight(GameLighting lighting) {
        // brightest on the flash then fades
        float end = beam.getAnimationDuration();
        float strength = age < FLASH_AT ? age / FLASH_AT : Math.max(0f, 1f - (age - FLASH_AT) / (end - FLASH_AT));

        lighting.addLight(position.x + FRAME_WIDTH / 2f, goose.getPosition().y + goose.getHeight() / 2f,
            LIGHT_RADIUS * strength, LIGHT_COLOUR, strength);
    }

    // draws in front of the goose
    @Override
    public float getSortY() {
        return goose.getSortY() - 1f;
    }

    @Override
    public float getWidth() {
        return FRAME_WIDTH;
    }

    @Override
    public float getHeight() {
        return FRAME_HEIGHT;
    }

    @Override
    public boolean isExpired() {
        return beam.isAnimationFinished(age);
    }
}
