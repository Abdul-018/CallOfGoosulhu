package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.world.Entity;

 //New class for the dropped fried fish on the ground that lures all geese to chase and watch it for 10 seconds
 
public class DroppedFish extends Entity {
    private static final float SIZE = 32f;
    private static final float DURATION = 10f;

    private final Vector2 center = new Vector2();
    private float timeRemaining = DURATION;
    private final Animation<TextureRegion> animation;

    public DroppedFish(Vector2 worldPos, Texture texture, Animation<TextureRegion> animation) {
        this.position.set(worldPos);
        this.texture = texture;
        this.animation = animation;
    }

    @Override
    public void update(float deltaTime) {
        timeRemaining = Math.max(0f, timeRemaining - deltaTime);
    }

    @Override
    public void interact(Entity other) {
        if (isExpired() || !(other instanceof Goose goose)) return;

        getCentre(center);
        goose.lureTo(center, timeRemaining);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isExpired() || texture == null) return;

        //Subtle wiggle while geese are watching it
        float wiggle = MathUtils.sin((DURATION - timeRemaining) * 10f) * 4f;
        batch.draw(
            animation.getKeyFrame(Item.animTime()),
            position.x, position.y,
            SIZE / 2f, SIZE / 2f,
            SIZE, SIZE,
            1f, 1f,
            wiggle
        );
    }

    @Override
    public boolean isExpired() {
        return timeRemaining <= 0f;
    }

    @Override
    public float getWidth() {
        return SIZE;
    }

    @Override
    public float getHeight() {
        return SIZE;
    }
}