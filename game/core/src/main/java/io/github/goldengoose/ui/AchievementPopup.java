package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.Gdx;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.goldengoose.assets.CogFonts;

public class AchievementPopup {
    
    private static final float XCOORD = 300;
    private static final float YCOORD = 300;
    private static final float WIDTH = 300;
    private static final float HEIGHT = 100;
    private static final float TITLE_X = 350;
    private static final float TITLE_Y = 350;
    private static final float BODY_X = 350;
    private static final float BODY_Y = 300;
    
    private static boolean visible = false;
    private static String achievementText= "";

    private static final Texture popup = new Texture(Gdx.files.internal("achievement-popup.png"));
    private static final BitmapFont font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 20);

    private static SpriteBatch batch = new SpriteBatch();

    public static void draw(){
        if (!visible) return;

        batch.begin();

        batch.draw(popup, XCOORD, YCOORD, WIDTH, HEIGHT);
        font.draw(batch, "ACHIEVEMENT UNLOCKED!", TITLE_X, TITLE_Y);
        font.draw(batch, achievementText, BODY_X, BODY_Y);

        batch.end();
    }

    public static void show(String text){
        achievementText = text;
        visible = true;
    }

    public void dispose(){
        batch.dispose();
    }


}
