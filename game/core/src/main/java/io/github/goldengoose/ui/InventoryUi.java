package io.github.goldengoose.ui;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goldengoose.player.Inventory;

public class InventoryUi implements Disposable {
    public static final int WIDTH = 50, HEIGHT = 33;

    private final Texture inventorySlotTexture;

    public InventoryUi(Assets assets) {
        inventorySlotTexture = assets.getTexture(Assets.INVENTORY_SLOT);
        
    }

    public void draw(SpriteBatch batch, float x, float y, float pixel) {
        for (int i = 0; i<Inventory.SIZE;i++){
            batch.draw(inventorySlotTexture, x+WIDTH, y, WIDTH * pixel, HEIGHT * pixel);
        }
        
    }

    @Override
    public void dispose() {
        inventorySlotTexture.dispose();
    }
}
