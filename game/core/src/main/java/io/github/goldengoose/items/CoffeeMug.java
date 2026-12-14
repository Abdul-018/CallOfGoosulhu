package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;


public class CoffeeMug extends Item {
    public static final String ID = "coffee";
    private static final float SPEED_MULTIPLIER = 2.0f;
    private static final float BOOST_DURATION = 10f;

    public CoffeeMug(Vector2 worldPos, Texture texture, Inventory inventory, AudioManager audio) {
        super(ID, "Coffee Mug", worldPos, texture, inventory, audio);
    }

    @Override
    public boolean use(Player player) {
        if (player == null) return false;
        player.applySpeedBoost(SPEED_MULTIPLIER, BOOST_DURATION);
        return true;
    }
}