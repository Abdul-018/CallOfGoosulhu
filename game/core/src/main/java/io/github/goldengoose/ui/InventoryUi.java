package io.github.goldengoose.ui;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goldengoose.items.Item;

public class InventoryUi implements Disposable {
    public static final int WIDTH = 50, HEIGHT = 33;

    private final Texture inventorySlotTexture;
    private final Texture inventorySlotSelectedTexture;

    public InventoryUi(Assets assets) {
        inventorySlotTexture = assets.getTexture(Assets.INVENTORY_SLOT);
        inventorySlotSelectedTexture = assets.getTexture(Assets.INVENTORY_SLOT_SELECTED);
    }

    public void draw(SpriteBatch batch, float x, float y, float pixel) {
        batch.draw(inventorySlotTexture, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    }

    public void drawSelected(SpriteBatch batch, float x, float y, float pixel) {
        batch.draw(inventorySlotSelectedTexture, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    }

    public void drawSlot(SpriteBatch batch, float x, float y, float pixel, boolean selected, Item item) {
        float slotWidth = WIDTH * pixel;
        float slotHeight = (HEIGHT * pixel) + 50;
        batch.draw(selected ? inventorySlotSelectedTexture : inventorySlotTexture, x, y, slotWidth, slotHeight);

        if (item != null && item.getTexture() != null) {
            float iconSize = Math.min(slotWidth, slotHeight) * 0.55f;
            float iconX = x + (slotWidth - iconSize) / 2f;
            float iconY = y + (slotHeight - iconSize) / 2f;
            batch.draw(item.getTexture(), iconX, iconY, iconSize, iconSize);
        }
    }

    @Override
    public void dispose() {
        //inventorySlotTexture.dispose();
    }
}