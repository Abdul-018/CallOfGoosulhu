package io.github.goldengoose.hidden_events;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.GameWorld;

public class GooseEnrage extends HiddenEvent {

    private static final float ENRAGE_DURATION_SECONDS = 20f;
    private static final float COOLDOWN_SECONDS = 30f;

    private final GameWorld world;

    private boolean enraged = false;
    private float enrageTimer = 0f;

    public GooseEnrage(GameWorld world) {
        super("Enraged geese",
            "The geese are enraged!",
            0, 0, 0, 0,
            COOLDOWN_SECONDS);
        this.world = world;

        for (Goose goose : world.getGeese()) {
            if (goose.isCorrupted()) {
                goose.setOnDisplaced(this::begin);
            }
        }
    }

    private void begin() {
        if (!trigger()) {
            return;
        }
        enraged = true;
        enrageTimer = ENRAGE_DURATION_SECONDS;
        setGeeseEnraged(true);
    }

    @Override
    protected boolean affects(Entity other) {
        return false;
    }

    @Override
    protected void onUpdate(float deltaTime) {
        if (!enraged) {
            return;
        }
        enrageTimer -= deltaTime;
        if (enrageTimer <= 0f) {
            enraged = false;
            setGeeseEnraged(false);
        }
    }

    private void setGeeseEnraged(boolean enraged) {
        for (Goose goose : world.getGeese()) {
            goose.setEnraged(enraged);
        }
    }

    public boolean isEnraged() {
        return enraged;
    }

    @Override
    public void renderDebug(ShapeRenderer shapes) {
    }
}
