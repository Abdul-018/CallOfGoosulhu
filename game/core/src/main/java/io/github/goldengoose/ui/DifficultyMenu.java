package io.github.goldengoose.ui;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.ui.DifficultyMenu.Difficulty;
import io.github.goldengoose.util.Utilities;


public class DifficultyMenu{
    private static final float REFERENCE_WIDTH = 800f;
    private static final float SCALE_X = 6f;
    private static final float SCALE_Y = 4.5f;
    private static final float PAGE_X = 51f;
    private static final float PAGE_Y = 18f;
    private static final float PAGE_WIDTH = 28f;
    private static final float PAGE_HEIGHT = 46f;
    private static final float PAGE_PADDING = 2f;
    private static final float LEFT_PAGE_X = 12f;
    private static final Color INK = new Color(0.23f, 0.15f, 0.2f, 1f);
    private static final Color SELECTED = new Color(219, 25, 25, 1f);


    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final GlyphLayout layout = new GlyphLayout();

    private final Texture texture;
    private boolean open = false;
    public static Difficulty difficulty = Difficulty.EASY;

    private Color easyColor;
    private Color mediumColor;
    private Color hardColor;

    public DifficultyMenu(Texture texture) {
        this.texture = texture;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public boolean isOpen() {
        return open; 
    }

    public enum Difficulty{
        EASY,
        MEDIUM,
        HARD
    }

    public void Difficulty(){
        switch(difficulty){
            case EASY:
                //game.setDifficulty(easy);
                break;
            case MEDIUM:
                //game.setDifficulty(medium);
                break;
            case HARD:
                //game.setDifficulty(hard);
                break;
        }
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void cycleDifficulty(){
        difficulty = Difficulty.values()[
            (difficulty.ordinal()+1) % Difficulty.values().length
        ];
    }



    public void draw(SpriteBatch batch, Viewport hud) {

        if (!open) return;

        update();

        float screenWidth = hud.getWorldWidth();
        float screenHeight = hud.getWorldHeight();
        float scale = screenWidth / REFERENCE_WIDTH;

        float sx = scale * SCALE_X;
        float sy = scale * SCALE_Y;

        float width = texture.getWidth() * sx;
        float height = texture.getHeight() * sy;

        float x = (screenWidth - width) / 2f;
        float y = (screenHeight - height) / 2f;

        batch.draw(texture, x, y, width, height);

        float pageWidth = (PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;
        float pageBottom = y + (PAGE_Y + PAGE_PADDING) * SCALE_Y;

        float leftPageX = x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = x + (PAGE_X + PAGE_PADDING) * SCALE_X;


        layout.setText(titleFont, "Select a difficulty", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);

        layout.setText(titleFont, "Easy", easyColor, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-25);

        layout.setText(titleFont, "Medium", mediumColor, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-75);

        layout.setText(titleFont, "Hard", hardColor, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-125);



    }

    public void update(){

        if (difficulty == Difficulty.EASY){
            easyColor = SELECTED;
            mediumColor = INK;
            hardColor = INK;
        }else if(difficulty == Difficulty.MEDIUM){
            easyColor = INK;
            mediumColor = SELECTED;
            hardColor = INK;
        }else{
            easyColor = INK;
            mediumColor = INK;
            hardColor = SELECTED;
        }



    }



    public void dispose() {
        titleFont.dispose();
    }


}