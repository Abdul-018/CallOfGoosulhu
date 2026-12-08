package io.github.goldengoose.ui;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goldengoose.player.Inventory;

public class DifficultyOverlay implements Disposable {

    private final Texture easyTexture;
    private final Texture mediumTexture;
    private final Texture hardTexture;

    public DifficultyOverlay(Assets assets){
        easyTexture = assets.getTexture(Assets.EASY_DIFFICULTY_ICON);
        mediumTexture = assets.getTexture(Assets.MEDIUM_DIFFICULTY_ICON);
        hardTexture = assets.getTexture(Assets.HARD_DIFFICULTY_ICON);

    }

    public void drawEasy(SpriteBatch batch, float x, float y, float size) {
        batch.draw(easyTexture, x, y, size, size);
    }

    public void drawMedium(SpriteBatch batch, float x, float y, float size) {
        batch.draw(mediumTexture, x, y, size, size);
    }

    public void drawHard(SpriteBatch batch, float x, float y, float size) {
        batch.draw(hardTexture, x, y, size, size);
    }

    @Override
    public void dispose() {
        easyTexture.dispose();
        mediumTexture.dispose();
        hardTexture.dispose();
    }



}