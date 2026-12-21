package io.github.goldengoose.hidden_events;

import com.badlogic.gdx.math.Rectangle;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Entity;

import java.util.List;

public class InventoryLock extends HiddenEvent {

    private static final float LOCK_SECONDS = 10f;
    private static final float COOLDOWN_SECONDS = 20f;

    private final Inventory inventory;
    private final List<Rectangle> pits;
    private final Rectangle playerBox = new Rectangle();

    public InventoryLock(Inventory inventory, List<Rectangle> pits) {
        super("Inventory lock", "Something from the pit grabbed your bag!", 0, 0, 0, 0, COOLDOWN_SECONDS);
        this.inventory = inventory;
        this.pits = pits;
    }

    // pits are solid, so the player only ever touches one and is never inside it
    @Override
    public boolean contains(Entity other) {
        if (!(other instanceof Player player)) {
            return false;
        }
        player.getHitbox(playerBox);
        for (Rectangle pit : pits) {
            if (playerBox.overlaps(pit)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onEnter(Entity entity) {
        if (trigger()) {
            inventory.lock(LOCK_SECONDS);
        }
    }
}
