package io.github.goldengoose.ui;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goldengoose.items.Item;

public class InventoryUi implements Disposable {
    public static final int WIDTH = 50, HEIGHT = 33;

    private final Texture inventorySlotTexture_1;
    private final Texture inventorySlotTexture_2;
    private final Texture inventorySlotTexture_3;
    private final Texture inventorySlotSelectedTexture_1;
    private final Texture inventorySlotSelectedTexture_2;
    private final Texture inventorySlotSelectedTexture_3;


    public InventoryUi(Assets assets) {
        inventorySlotTexture_1 = assets.getTexture(Assets.INVENTORY_SLOT_1);
        inventorySlotTexture_2 = assets.getTexture(Assets.INVENTORY_SLOT_2);
        inventorySlotTexture_3 = assets.getTexture(Assets.INVENTORY_SLOT_3);

        inventorySlotSelectedTexture_1 = assets.getTexture(Assets.INVENTORY_SLOT_SELECTED_1);
        inventorySlotSelectedTexture_2 = assets.getTexture(Assets.INVENTORY_SLOT_SELECTED_2);
        inventorySlotSelectedTexture_3 = assets.getTexture(Assets.INVENTORY_SLOT_SELECTED_3);

    }

    // public void draw(SpriteBatch batch, float x, float y, float pixel) {
    //     batch.draw(inventorySlotTexture_1, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    //     batch.draw(inventorySlotTexture_2, x, y, 2*WIDTH*pixel, (HEIGHT * pixel) + 50);
    //     batch.draw(inventorySlotTexture_3, x, y, 3*WIDTH*pixel, (HEIGHT * pixel) + 50);
    // }

    // public void drawSelected(SpriteBatch batch, float x, float y, float pixel, int slot_selected) {
    //     if (slot_selected == 1){
    //         batch.draw(inventorySlotSelectedTexture_1, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    //     }else if (slot_selected == 2){
    //         batch.draw(inventorySlotSelectedTexture_2, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    //     }else{
    //         batch.draw(inventorySlotSelectedTexture_3, x, y, WIDTH*pixel, (HEIGHT * pixel) + 50);
    //     }
    // }

    public void drawSlot(SpriteBatch batch, float x, float y, float pixel, boolean selected, Item item, int slotIndex) {
        float slotWidth = WIDTH * pixel;
        float slotHeight = (HEIGHT * pixel) + 50;

        Texture slotTexture; 

        if (slotIndex == 0){
            slotTexture = selected ? inventorySlotSelectedTexture_1 : inventorySlotTexture_1;
        }else if (slotIndex == 1){
            slotTexture = selected ? inventorySlotSelectedTexture_2 : inventorySlotTexture_2;
        }else{
            slotTexture = selected ? inventorySlotSelectedTexture_3 : inventorySlotTexture_3;
        }
        
        batch.draw(slotTexture, x, y, slotWidth, slotHeight);


        if (item != null && item.getTexture() != null) {
            float iconSize = Math.min(slotWidth, slotHeight) * 0.55f;
            float iconX = x + (slotWidth - iconSize) / 2f;
            float iconY = y + (slotHeight - iconSize) / 2f;
            batch.draw(item.getIconRegion(), iconX, iconY, iconSize, iconSize);
        }
    }

    public void drawIconSlot(SpriteBatch batch, float x, float y, float size, Item item) {
        batch.draw(inventorySlotTexture_1, x, y, size, size);
        item.drawIcon(batch, x + size * 0.275f, y + size * 0.275f, size * 0.45f);
    }

    @Override
    public void dispose() {
        //inventorySlotTexture.dispose();
    }
}