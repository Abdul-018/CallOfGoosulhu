package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.Gdx;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.goldengoose.assets.CogFonts;

// New code!

/**
 * The Achivement Popup is triggered when a new achievement is unlocked.
 * A window is temporarily displayed showing the achievement and the condition.
 */

public class AchievementPopup {
    
    private static float XCOORD = 350;
    private static float YCOORD = 650;
    private static final float WIDTH = 600;
    private static final float HEIGHT = 150;
    
    private static boolean visible = false;
    private static String achievementText= "";
    private static String achievementDescription= "";

    private static final Texture popup = new Texture(Gdx.files.internal("achievement-popup.png"));
    private static final BitmapFont title_font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 32);
    private static final BitmapFont name_font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 25);
    private static final BitmapFont desc_font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 20);


    private static final Color MOSS = Color.valueOf("78925A");
    private static final Color PARCHMENT = Color.valueOf("E8D5B0");
    private static final Color TAN = Color.valueOf("D0A56B");
    private static final Color COST = Color.valueOf("E8863A");

    private static SpriteBatch batch = new SpriteBatch();

    private static float timer = 0f;

    private static float alpha=0f;
    private static final float FADE_IN_TIME = 0.5f;
    private static final float DISPLAY_TIME = 5f;
    private static final float FADE_OUT_TIME = 1f;

    // Draws the popup at the top of the screen, with the name of the achievement unlocked
    public static void draw(Viewport viewport){
        if (!visible) return;

        timer += Gdx.graphics.getDeltaTime();

        if (timer < FADE_IN_TIME){
            alpha = timer/FADE_IN_TIME;
        }else if (timer < FADE_IN_TIME + DISPLAY_TIME){
            alpha = 1f;
        }else if (timer < FADE_IN_TIME + DISPLAY_TIME + FADE_OUT_TIME){
            float fadeOutTimer = timer - FADE_IN_TIME - DISPLAY_TIME;
            alpha = 1f- (fadeOutTimer/FADE_OUT_TIME);
        }else{
            alpha = 0f;
            visible = false;
            return;
        }

        // keeps it top middle even if u resize the window
        XCOORD = (viewport.getWorldWidth() - WIDTH)/2;
        YCOORD = viewport.getWorldHeight() - HEIGHT - 10;
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();
        batch.setColor(1f, 1f,1f,alpha);

        batch.draw(popup, XCOORD, YCOORD, WIDTH, HEIGHT);

        GlyphLayout titleLayout = new GlyphLayout();
        GlyphLayout bodyLayout = new GlyphLayout();
        GlyphLayout descLayout = new GlyphLayout();

        String title = "ACHIEVEMENT UNLOCKED!";

        title_font.setColor(PARCHMENT.r, PARCHMENT.g, PARCHMENT.b, alpha);
        name_font.setColor(MOSS.r, MOSS.g, MOSS.b, alpha);
        desc_font.setColor(TAN.r, TAN.g, TAN.b, alpha);

        titleLayout.setText(title_font, title);
        bodyLayout.setText(name_font, achievementText);
        descLayout.setText(desc_font, achievementDescription);

        float titleX = XCOORD + (WIDTH - titleLayout.width) / 2;
        float bodyX = XCOORD + (WIDTH - bodyLayout.width) /2;
        float descX = XCOORD + (WIDTH - descLayout.width) /2;

        float titleY = YCOORD + HEIGHT * 0.75f;
        float bodyY = YCOORD + HEIGHT * 0.45f;
        float descY = YCOORD + HEIGHT* 0.25f;


        title_font.draw(batch, title, titleX, titleY);
        name_font.draw(batch, achievementText, bodyX, bodyY);
        desc_font.draw(batch, achievementDescription, descX, descY);

        batch.end();

        batch.setColor(Color.WHITE);
        title_font.setColor(Color.WHITE);
        name_font.setColor(Color.WHITE);
        desc_font.setColor(Color.WHITE);
    }

    public static void show(String text, String description){
        achievementText = text;
        achievementDescription = description;
        visible = true;
        timer = 0f;
        alpha = 0f;
    }

    public void dispose(){
        batch.dispose();
    }


}
