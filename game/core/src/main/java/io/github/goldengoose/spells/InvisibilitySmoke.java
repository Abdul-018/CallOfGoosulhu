package io.github.goldengoose.spells;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Entity;

// New code
/**
 * the puff of smoke when u go invisible, plays once over the player then disappears
 */
public class InvisibilitySmoke extends Entity {
    private static final int FRAME_SIZE = 64;
    private static final float FRAME_TIME = 0.06f;

    private final Animation<TextureRegion> puff;
    private final Player player;
    private float age = 0f;

    public InvisibilitySmoke(float feetX, float feetY, Player player, Texture texture) {
        this.texture = texture;
        this.player = player;
        this.position.set(feetX - FRAME_SIZE / 2f, feetY);

        puff = new Animation<>(FRAME_TIME, TextureRegion.split(texture, FRAME_SIZE, FRAME_SIZE)[0]);
        puff.setPlayMode(Animation.PlayMode.NORMAL);
    }

    @Override
    public void update(float deltaTime) {
        age += deltaTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(puff.getKeyFrame(age), position.x, position.y, FRAME_SIZE, FRAME_SIZE);
    }

    // lower sortY gets drawn later, so this keeps the smoke in front of the player
    @Override
    public float getSortY() {
        return player.getSortY() - 1f;
    }

    @Override
    public float getWidth() {
        return FRAME_SIZE;
    }

    @Override
    public float getHeight() {
        return FRAME_SIZE;
    }

    @Override
    public boolean isExpired() {
        return puff.isAnimationFinished(age);
    }
}
