package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;

//NEW coffee mug class which increases player speed for set duration when dropped

public class CoffeeMug extends Item {
    public static final String ID = "coffee";
    public static final int PRICE = 30;
    private static final float SPEED_MULTIPLIER = 2.0f;
    private static final float BOOST_DURATION = 15f;

    public CoffeeMug(Vector2 worldPos, Texture texture, Texture sheet, Inventory inventory, AudioManager audio) {
        super(ID, "Coffee Mug", worldPos, texture, inventory, audio);
        setArtBounds(2, 0, 14, 15);
        setPrice(PRICE);
        setEffect("2X SPEED 15S");
        setAnimation(loop(sheet, 16, 16));
    }

    @Override
    public boolean use(Player player) {
        if (player == null) return false;
        player.applySpeedBoost(SPEED_MULTIPLIER, BOOST_DURATION);
        return true;
    }
}