package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;

/**
 * Collectible item, when the player uses it they run much faster through mud (like soul speed boots in
 * minecraft) and a bit faster everywhere else, for the rest of the run
 */
public class SoulBoots extends Item {
    public static final String ID = "soul_boots";
    public static final int PRICE = 150;

    public SoulBoots(Vector2 worldPos, Texture texture, Inventory inventory, AudioManager audio) {
        super(ID, "Soul Boots", worldPos, texture, inventory, audio);
        setArtBounds(2, 0, 28, 31);
        setPrice(PRICE);
        setEffect("FASTER ALL RUN");
    }

    @Override
    public boolean use(Player player) {
        if (player == null || player.hasSoulBoots()) return false;
        player.equipSoulBoots();
        return true;
    }
}
