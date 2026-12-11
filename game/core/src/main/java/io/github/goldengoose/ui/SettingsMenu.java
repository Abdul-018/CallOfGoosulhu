package io.github.goldengoose.ui;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.screen.MainMenuScreen;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent;

public class SettingsMenu{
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
    private static final float TEXT_BOX_HEIGHT = 28f;
    private static final float OPTION_SPACING = 30f;


    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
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

    private TextButton easyButton;
    private TextButton mediumButton;
    private TextButton hardButton;
    

    public SettingsMenu(Texture texture, MainMenuScreen mainMenu) {
        this.texture = texture;
        this.mainMenu = mainMenu;

        // uses the menus viewport so the box doesnt end up in a random spot
        stage = new Stage(mainMenu.stage.getViewport());
        skin = new Skin(Gdx.files.internal("uiskin.json"));
        textField = new TextField("", skin);

        stage.addActor(textField);

        easyButton = new TextButton("EASY", UiStyles.button(titleFont));
        mediumButton = new TextButton("MEDIUM", UiStyles.button(titleFont));
        hardButton = new TextButton("HARD", UiStyles.button(titleFont));

    }

    public void setOpen(boolean open) {
        this.open = open;

        if (open){
            // menu stage too so the back button works
            Gdx.input.setInputProcessor(new InputMultiplexer(stage, mainMenu.stage));
        }else{
            stage.setKeyboardFocus(null);
            Gdx.input.setInputProcessor(mainMenu.stage);
        }
    }

    public boolean isOpen() {
        return open; 
    }

    public void draw(SpriteBatch batch, Viewport hud) {

        if (!open) return;

        update();

        float screenWidth = hud.getWorldWidth();
        float screenHeight = hud.getWorldHeight();

        // copied from TutMenu
        float width = texture.getWidth() * SCALE_X;
        float height = texture.getHeight() * SCALE_Y;

        float x = (screenWidth - width) / 2f;
        float y = (screenHeight - height) / 2f;

        batch.flush();
        ScreenUtils.clear(Color.BLACK);
        batch.draw(texture, x, y, width, height);

        float pageWidth = (PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;

        float leftPageX = x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = x + (PAGE_X + PAGE_PADDING) * SCALE_X;

        layout.setText(titleFont, "Name", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float underTitle = pageTop - layout.height - 20f;

        textField.setPosition(leftPageX, underTitle - TEXT_BOX_HEIGHT);
        
        textField.setColor(TEXT_BOX_COLOR);
        textField.setSize(pageWidth, TEXT_BOX_HEIGHT);

        easyButton.setPosition(rightPageX+27, y+200);
        mediumButton.setPosition(rightPageX+27, y+150);
        hardButton.setPosition(rightPageX+27, y+100);


        // otherwise the book draws over the box
        batch.flush();
        stage.act(Gdx.graphics.getDeltaTime());
        stage.addActor(easyButton);
        stage.addActor(mediumButton);
        stage.addActor(hardButton);
        stage.draw();

        layout.setText(titleFont, "Difficulty", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop);

    }

    public void update(){

        String nameInput = textField.getText();
        Player.changeName(nameInput);

        textField.setTextFieldListener((textField,c)->{
            if (c=='\n'){
                stage.setKeyboardFocus(null);
            }
        });

        easyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(Difficulty.EASY);
                easyButton.getLabel().setColor(Color.FIREBRICK);
                mediumButton.getLabel().setColor(Color.WHITE);
                hardButton.getLabel().setColor(Color.WHITE);
            }
        });

        mediumButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(Difficulty.MEDIUM);
                easyButton.getLabel().setColor(Color.WHITE);
                mediumButton.getLabel().setColor(Color.FIREBRICK);
                hardButton.getLabel().setColor(Color.WHITE);
            }
        });

        hardButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(Difficulty.HARD);
                easyButton.getLabel().setColor(Color.WHITE);
                mediumButton.getLabel().setColor(Color.WHITE);
                hardButton.getLabel().setColor(Color.FIREBRICK);
            }
        });


    }

    public void dispose() {
        titleFont.dispose();
        stage.dispose();
        skin.dispose();
    }

}