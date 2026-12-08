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
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.GameSession.Difficulty;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.screen.MainMenuScreen;

public class SettingsMenu{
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
    private static final Color TEXT_BOX_COLOR = new Color(0.5412f, 0.3922f, 0.1804f,.75f);


    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 30);
    private final GlyphLayout layout = new GlyphLayout();

    private final Texture texture;
    private boolean open = false;

    private Color easyColor;
    private Color mediumColor;
    private Color hardColor;

    private Stage stage;
    private Skin skin;
    private TextField textField;
    
    private MainMenuScreen mainMenu;

    public SettingsMenu(Texture texture, MainMenuScreen mainMenu) {
        this.texture = texture;
        this.mainMenu = mainMenu;

        stage = new Stage();
        skin = new Skin(Gdx.files.internal("uiskin.json"));
        textField = new TextField("", skin);

        stage.addActor(textField);

    }

    public void setOpen(boolean open) {
        this.open = open;

        if (open){
            Gdx.input.setInputProcessor(stage);
        }else{
            stage.setKeyboardFocus(null);
            Gdx.input.setInputProcessor(mainMenu.stage);
            System.out.println(Player.name);
            System.out.println(GameSession.difficulty);
        }
    }

    public boolean isOpen() {
        return open; 
    }

    public void draw(SpriteBatch batch, Viewport hud) {

        if (!open) return;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)){
            setOpen(false);

            return;
        }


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

        batch.flush();
        ScreenUtils.clear(Color.BLACK);
        batch.draw(texture, x, y, width, height);

        float pageWidth = 100+(PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = 200+y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;
        float pageBottom = y + (PAGE_Y + PAGE_PADDING) * SCALE_Y;

        float leftPageX = 100+x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = 250+x + (PAGE_X + PAGE_PADDING) * SCALE_X;

        layout.setText(titleFont, "Name", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);

        textField.setPosition(leftPageX +25, pageTop-100);
        
        textField.setColor(TEXT_BOX_COLOR);
        textField.setSize(200,50);

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

        layout.setText(titleFont, "Difficulty", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop);

        layout.setText(titleFont, "Easy", easyColor, pageWidth, Align.left, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-100);

        layout.setText(titleFont, "Medium", mediumColor, pageWidth, Align.left, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-150);

        layout.setText(titleFont, "Hard", hardColor, pageWidth, Align.left, true);
        titleFont.draw(batch, layout, rightPageX, pageTop-200);

        layout.setText(titleFont, "Esc to go back", hardColor, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, 500, pageTop-450);
    }

    public void update(){

        if (GameSession.difficulty == GameSession.Difficulty.EASY){
            easyColor = SELECTED;
            mediumColor = INK;
            hardColor = INK;
        }else if(GameSession.difficulty == GameSession.Difficulty.MEDIUM){
            easyColor = INK;
            mediumColor = SELECTED;
            hardColor = INK;
        }else{
            easyColor = INK;
            mediumColor = INK;
            hardColor = SELECTED;
        }

        String nameInput = textField.getText();
        Player.changeName(nameInput);

        textField.setTextFieldListener((textField,c)->{
            if (c=='\n'){
                stage.setKeyboardFocus(null);
            }
        });

    }

    public void dispose() {
        titleFont.dispose();
        stage.dispose();
        skin.dispose();
    }

}