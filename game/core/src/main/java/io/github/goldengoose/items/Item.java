package io.github.goldengoose.items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.util.InputManager;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.Score;

/**
 * Base class for collectible and usable items.
 * Handles world rendering, bobbing animation, player pickup collision, and inventory usage.
 */
public abstract class Item extends Entity {
    private static final float DEFAULT_SIZE = 32f;
    private static final float BOB_HEIGHT = 3f;
    private static final float BOB_SPEED = 3.5f;
    private static final float DISPLAY_SIZE = 24f;

    private static final float BUY_RANGE = 40f;
    private static Item nearbyItem;
    private static long nearbyFrame = -10;

    protected final String id;
    protected final String name;
    protected final Inventory inventory;
    protected final AudioManager audio;

    private final Rectangle itemBox = new Rectangle();
    private final Rectangle playerBox = new Rectangle();
    private final Vector2 centre = new Vector2();
    private final Vector2 playerCentre = new Vector2();
    private float size = DEFAULT_SIZE;
    private boolean collected = false;
    private float bobTime = 0f;
    private int artX, artY, artW, artH;

    private int price = 0;
    private String effect = "";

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

    public void setPrice(int price) {
        this.price = Math.max(0, price);
    }

    public int getPrice() {
        return price;
    }

    protected void setEffect(String effect) {
        this.effect = effect;
    }

    protected void setArtBounds(int x, int y, int w, int h) {
        artX = x;
        artY = y;
        artW = w;
        artH = h;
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
        if (texture == null) return;
        if (collected) return;

        float bobOffset = MathUtils.sin(bobTime * BOB_SPEED) * BOB_HEIGHT;
        if (artW <= 0 || artH <= 0) {
            batch.draw(texture, position.x, position.y + bobOffset, size, size);
        } else {
            float scale = DISPLAY_SIZE / Math.max(artW, artH);
            float drawW = artW * scale;
            float drawH = artH * scale;
            batch.draw(texture,
                position.x + (size - drawW) / 2f, position.y + (size - drawH) / 2f + bobOffset, drawW, drawH,
                artX, artY, artW, artH, false, false);
        }
    }

    public static Item getFocusedItem() {
        if (nearbyItem == null || nearbyItem.collected) return null;
        if (Gdx.graphics.getFrameId() - nearbyFrame > 1) return null;
        return nearbyItem;
    }

    public void drawIcon(SpriteBatch batch, float x, float y, float box) {
        if (texture == null) return;
        if (artW <= 0 || artH <= 0) {
            batch.draw(texture, x, y, box, box);
            return;
        }
        float scale = box / Math.max(artW, artH);
        float w = artW * scale;
        float h = artH * scale;
        batch.draw(texture, x + (box - w) / 2f, y + (box - h) / 2f, w, h, artX, artY, artW, artH, false, false);
    }

    public String getEffect() {
        return effect;
    }

    @Override
    public void interact(Entity other) {
        if (collected || !(other instanceof Player player)) return;

        if (price > 0) {
            getCentre(centre);
            player.getCentre(playerCentre);
            if (centre.dst2(playerCentre) <= BUY_RANGE * BUY_RANGE) {
                nearbyItem = this;
                nearbyFrame = Gdx.graphics.getFrameId();
                if (InputManager.interact()) tryBuy();
            } else if (nearbyItem == this) {
                nearbyItem = null;
            }
            return;
        }

        itemBox.set(position.x, position.y, size, size);
        player.getHitbox(playerBox);
        if (itemBox.overlaps(playerBox) && inventory != null && inventory.pickup(this)) {
            collected = true;
            if (audio != null) {
                audio.play(Assets.SFX_KEYCARD_PICKUP, 0.8f, 0.1f);
            }
        }
    }

    private void tryBuy() {
        if (inventory == null) return;

        if (!inventory.hasSpace() || Score.get() < price) {
            if (audio != null) {
                audio.play(Assets.SFX_SPELL_FAIL, 0.5f, 0.1f);
            }
            return;
        }

        Score.spend(price);
        inventory.pickup(this);
        collected = true;
        if (audio != null) {
            audio.play(Assets.SFX_KEYCARD_PICKUP, 0.8f, 0.1f);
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
}
