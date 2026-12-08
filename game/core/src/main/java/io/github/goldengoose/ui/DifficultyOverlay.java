package io.github.goldengoose.ui;

import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.goldengoose.player.Inventory;

public class DifficultyOverlay implements Disposable {

    private final int DIFFICULTY_X = 20;
    private final int DIFFICULTY_Y = 465;
    private final int ICON_WIDTH = 100;
    private final int ICON_HEIGHT = 100;

    private final Texture easyTexture;
    private final Texture mediumTexture;
    private final Texture hardTexture;

    public DifficultyOverlay(Assets assets){
        easyTexture = assets.getTexture(Assets.EASY_DIFFICULTY_ICON);
        mediumTexture = assets.getTexture(Assets.MEDIUM_DIFFICULTY_ICON);
        hardTexture = assets.getTexture(Assets.HARD_DIFFICULTY_ICON);

    }

    public void drawEasy(SpriteBatch batch) {
        batch.draw(easyTexture, DIFFICULTY_X, DIFFICULTY_Y, ICON_WIDTH, ICON_HEIGHT);
    }

    public void drawMedium(SpriteBatch batch) {
        batch.draw(mediumTexture, DIFFICULTY_X, DIFFICULTY_Y, ICON_WIDTH, ICON_HEIGHT);
    }

    public void drawHard(SpriteBatch batch) {
        batch.draw(hardTexture, DIFFICULTY_X, DIFFICULTY_Y, ICON_WIDTH, ICON_HEIGHT);
    }

    @Override
    public void dispose() {
        easyTexture.dispose();
        mediumTexture.dispose();
        hardTexture.dispose();
    }



}