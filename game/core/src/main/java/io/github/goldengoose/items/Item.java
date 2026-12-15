package io.github.goldengoose.items;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Entity;

/**
 * Base class for collectible and usable items.
 * Handles world rendering, bobbing animation, player pickup collision, and inventory usage.
 */
public abstract class Item extends Entity {
    private static final float DEFAULT_SIZE = 32f;
    private static final float BOB_HEIGHT = 3f;
    private static final float BOB_SPEED = 3.5f;

    protected final String id;
    protected final String name;
    protected final Inventory inventory;
    protected final AudioManager audio;

    private final Rectangle itemBox = new Rectangle();
    private final Rectangle playerBox = new Rectangle();
    private float size = DEFAULT_SIZE;
    private boolean collected = false;
    private float bobTime = 0f;

    public Item(String id, String name, Vector2 worldPos, Texture texture, Inventory inventory, AudioManager audio) {
        this.id = id;
        this.name = name;
        this.position.set(worldPos);
        this.texture = texture;
        this.inventory = inventory;
        this.audio = audio;
    }

    /**
     * Defines what happens when the player activates this item from their inventory.
     * @param player the player using the item
     * @return true if the item was successfully used and should be consumed
     */

    public abstract boolean use(Player player);

    /**
     * Whether this item is removed from the inventory after being used.
     * Override to return false for reusable key items.
     */
    
    public boolean isConsumable() {
        return true;
    }

    protected void setSize(float size) {
        this.size = size;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Texture getTexture() {
        return texture;
    }
    protected void setTexture(Texture textureInput) {
        texture = textureInput;
    }
    

    @Override
    public void update(float deltaTime) {
        bobTime += deltaTime;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (collected || texture == null) return;
        float bobOffset = MathUtils.sin(bobTime * BOB_SPEED) * BOB_HEIGHT;
        batch.draw(texture, position.x, position.y + bobOffset, size, size);
    }

    @Override
    public void interact(Entity other) {
        if (collected || !(other instanceof Player player)) return;

        itemBox.set(position.x, position.y, size, size);
        player.getHitbox(playerBox);
        if (itemBox.overlaps(playerBox) && inventory != null && inventory.pickup(this)) {
            collected = true;
            if (audio != null) {
                audio.play(Assets.SFX_KEYCARD_PICKUP, 0.8f, 0.1f);
            }
        }
    }

    @Override
    public boolean isExpired() {
        return collected;
    }

    @Override
    public float getWidth() {
        return size;
    }

    @Override
    public float getHeight() {
        return size;
    }

    public void addBobTime(float deltaTime){
        bobTime += deltaTime;
    }
}