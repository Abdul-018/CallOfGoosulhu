package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.Gdx;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.goldengoose.assets.CogFonts;

// New code
// Creates popups when achievements are achieved
public class AchievementPopup {
    
    private static final float XCOORD = 350;
    private static final float YCOORD = 650;
    private static final float WIDTH = 600;
    private static final float HEIGHT = 150;
    
    private static boolean visible = false;
    private static String achievementText= "";

    private static final Texture popup = new Texture(Gdx.files.internal("achievement-popup.png"));
    private static final BitmapFont font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 25);

    private static SpriteBatch batch = new SpriteBatch();

    private static float timer = 0;
    private static final float DISPLAY_TIME = 3f;

    // Draws the popup at the top of the screen, with the name of the achievement unlocked
    public static void draw(){
        if (!visible) return;

        timer -= Gdx.graphics.getDeltaTime();
        if (timer <= 0){
            visible = false;
            return;
        }

        batch.begin();

        batch.draw(popup, XCOORD, YCOORD, WIDTH, HEIGHT);

        GlyphLayout titleLayout = new GlyphLayout();
        GlyphLayout bodyLayout = new GlyphLayout();

        String title = "ACHIEVEMENT UNLOCKED!";


        font.setColor(Color.FIREBRICK);
        titleLayout.setText(font, title);
        bodyLayout.setText(font, achievementText);

        float titleX = XCOORD + (WIDTH - titleLayout.width) / 2;
        float bodyX = XCOORD + (WIDTH - bodyLayout.width) /2;

        float titleY = YCOORD + HEIGHT * 0.7f;
        float bodyY = YCOORD + HEIGHT * 0.4f;


        font.draw(batch, title, titleX, titleY);
        font.draw(batch, achievementText, bodyX, bodyY);

        batch.end();
    }

    public static void show(String text){
        achievementText = text;
        visible = true;
        timer = DISPLAY_TIME;
    }

    public void dispose(){
        batch.dispose();
    }


}
