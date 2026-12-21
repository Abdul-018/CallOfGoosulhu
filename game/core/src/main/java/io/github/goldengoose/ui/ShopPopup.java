package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.items.Item;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.world.Score;

public class ShopPopup {
    private static final Color MOSS = Color.valueOf("78925A");
    private static final Color PARCHMENT = Color.valueOf("E8D5B0");
    private static final Color TAN = Color.valueOf("D0A56B");
    private static final Color COST = Color.valueOf("E8863A");
    private static final Color SHORT = Color.valueOf("E0675A");
    private static final Color FULL = Color.valueOf("9A8F86");

    private final Texture plate;
    private final Animation<TextureRegion> key;
    private final GlyphLayout layout = new GlyphLayout();

    public ShopPopup(Assets assets) {
        plate = assets.getTexture(Assets.SHOP_POPUP);
        TextureRegion[] frames = TextureRegion.split(assets.getTexture(Assets.INTERACT_KEY), 16, 16)[0];
        key = new Animation<>(0.5f, frames);
        key.setPlayMode(Animation.PlayMode.LOOP);
    }

    public void draw(SpriteBatch batch, BitmapFont font, InventoryUi slotUi, Item item, Inventory inventory,
                     float p, float left, float right, float baseY, float rowHeight, float time) {
        float avail = right - left;
        if (avail < 80f * p) return;

        float h = 40f * p;
        float w = Math.min(avail, 140f * p);
        float x = Math.round(left + (avail - w) / 2f);
        float y = Math.round(baseY + (rowHeight - h) / 2f);

        batch.draw(plate, x, y, w, h);

        float ix = x + 4f * p;
        float iy = y + 4f * p;
        float iw = w - 8f * p;
        float ih = h - 8f * p;
        slotUi.drawIconSlot(batch, ix, iy, ih, item);

        float tx = ix + ih + 2f * p;
        float tw = ix + iw - tx - 2f * p;

        float previousScale = font.getData().scaleX;
        font.getData().setScale(1f);
        float base = font.getLineHeight();
        float scale = Math.min(1.6f, (ih - 2f * p) / (3.4f * base));
        float line = base * scale;

        int price = item.getPrice();
        boolean full = inventory != null && !inventory.hasSpace();
        boolean tooExpensive = !full && Score.get() < price;

        float nameTop = iy + ih;
        text(batch, font, item.getName().toUpperCase(), tx, nameTop, tw, scale, PARCHMENT, false);
        text(batch, font, item.getEffect(), tx, nameTop - line * 1.05f, tw, scale * 0.85f, MOSS, false);

        float footerTop = nameTop - line * 2.05f - 2f * p;
        Color footerColour = full ? FULL : tooExpensive ? SHORT : COST;
        text(batch, font, "COST " + price, tx + tw * 0.5f, footerTop, tw * 0.5f, scale, footerColour, true);

        float leftWidth = tw * 0.5f - p;
        if (full || tooExpensive) {
            String message = full ? "BAG FULL" : "NEED " + (price - Score.get()) + " MORE";
            text(batch, font, message, tx, footerTop, leftWidth, scale, full ? FULL : SHORT, false);
        } else {
            float keySize = line * 0.95f;
            batch.draw(key.getKeyFrame(time), tx, footerTop - keySize, keySize, keySize);
            text(batch, font, "BUY", tx + keySize + 2f * p, footerTop, leftWidth - keySize - 2f * p, scale, TAN, false);
        }

        font.getData().setScale(previousScale);
        font.setColor(Color.WHITE);
    }

    private void text(SpriteBatch batch, BitmapFont font, String text, float x, float topY, float maxWidth,
                      float scale, Color colour, boolean alignRight) {
        font.getData().setScale(scale);
        layout.setText(font, text, colour, 0, Align.left, false);
        float drawX = alignRight ? x + maxWidth - layout.width : x;
        font.draw(batch, layout, Math.round(drawX), Math.round(topY));
    }
}
