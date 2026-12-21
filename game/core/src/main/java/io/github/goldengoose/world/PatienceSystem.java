package io.github.goldengoose.world;

import java.util.List;

import com.badlogic.gdx.math.MathUtils;

import io.github.goldengoose.goose.Goose;

/**
 * FR_PATIENCE: "Will reduce the patience level on each nearby honk and refill when in a “safe” zone."
 *
 * Drains patience while geese are chasing or swarming the player (trapped geese don't count), and it
 * refills when they are not. When it runs out the player turns into a goose.
 */
public class PatienceSystem {

    private static final float RESTORE_PER_SECOND = 0.1f;
    private static final float DRAIN_PER_SECOND = 0.053f;
    private static final float CHASE_DRAIN = 0.267f;

    private float patience = 1.0f;

    public void update(float delta, List<Goose> geese, boolean playerTeleporting, float drainMult) {
        // Patience scales with number of geese surrounding player
        float pressure = 0f;

        for (Goose goose : geese) {
            // no patience loss mid teleport, ur invulnerable till the flash goes
            if (playerTeleporting) break;
            if (goose.isTrapped()) continue;
            if (goose.isPurified()) continue;
            // if theres a wall in the way it shouldnt be able to hurt u, took me way too long to work out this was the bug
            if (!goose.hasLineOfSight()) continue;
            if (goose.isSwarming()) {
                pressure += 1f;
            } else if (goose.isChasing()){
                pressure += CHASE_DRAIN;
            }
        }

        if (pressure > 0) {
            patience -= drainMult*(DRAIN_PER_SECOND * pressure * delta);
        } else {
            patience += RESTORE_PER_SECOND * delta;
        }

        patience = MathUtils.clamp(patience, 0.0f, 1.0f);
    }

    public void restore(float amount) {
        patience = MathUtils.clamp(patience + amount, 0.0f, 1.0f);
    }

    public float getPatience() {
        return patience;
    }

    public boolean isTransformed() {
        return patience <= 0.0f;
    }
}
