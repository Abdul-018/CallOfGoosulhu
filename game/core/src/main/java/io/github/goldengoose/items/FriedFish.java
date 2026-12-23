package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.GameSession;

/**
 * Collectible Fried Fish item. When used, drops on the ground to distract all geese for 10 seconds.
 */
public class FriedFish extends Item {
    public static final String ID = "fried_fish";
    public static final int PRICE = 50;
    private final GameSession session;

    public FriedFish(Vector2 worldPos, Texture texture, Texture sheet, Inventory inventory, AudioManager audio, GameSession session) {
        super(ID, "Fried Fish", worldPos, texture, inventory, audio);
        setArtBounds(3, 7, 27, 16);
        setPrice(PRICE);
        setEffect("LURE GEESE 10S");
        setAnimation(loop(sheet, 32, 32));
        this.session = session;
    }

    @Override
    public boolean use(Player player) {
        if (player == null || session == null) return false;

        Vector2 dropPos = new Vector2(
            player.getPosition().x + (player.getWidth() - getWidth()) / 2f,
            player.getPosition().y
        );
        session.getWorld().addEntity(new DroppedFish(dropPos, texture, getAnimation()));

        if (audio != null) {
            audio.play(Assets.SFX_BREAD_DISPENSED, 0.8f, 0.1f);
        }
        return true;
    }
}