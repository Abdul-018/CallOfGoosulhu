package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;

/**
 * Collectible item, when player picks it up, they run faster through the mud like soul speed boots in minecraft
 */
public class SoulBoots extends Item {
    public static final String ID = "soul_boots";

    public SoulBoots(Vector2 worldPos, Texture texture, Inventory inventory, AudioManager audio) {
        super(ID, "Soul Boots", worldPos, texture, inventory, audio);
    }

    @Override
    public boolean use(Player player) {
        if (player == null || player.hasSoulBoots()) return false;
        player.equipSoulBoots();
        return true;
    }
}
