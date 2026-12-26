package io.github.goldengoose.ui;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.world.GameSession;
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
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

// New Code
// Creates a settings menu where the player enters their name, chooses a skin and difficulty
// The menu is rendered in when the play button is pressed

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
    private static final Color TEXT_BOX_COLOR = new Color(0.5412f, 0.3922f, 0.1804f,.75f);
    private static final float TEXT_BOX_HEIGHT = 28f;

    

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    
    private TextButton selectEasy;
    private TextButton selectMedium;
    private TextButton selectHard;
    private Table difficultyTable;


    private final GlyphLayout layout = new GlyphLayout();

    private final Texture texture;
    private boolean open = false;

    private Stage stage;
    private Skin skin;
    private TextField textField;
    
    private MainMenuScreen mainMenu;

    private ImageButton skin_1_button;
    private ImageButton skin_2_button;
    private ImageButton skin_3_button;
    private ImageButton skin_4_button;

    private final Table skinTable;

    private final Texture skin_1 = new Texture(Gdx.files.internal(Assets.SKIN_1));
    private final Texture skin_2 = new Texture(Gdx.files.internal(Assets.SKIN_2));
    private final Texture skin_3 = new Texture(Gdx.files.internal(Assets.SKIN_3));
    private final Texture skin_4 = new Texture(Gdx.files.internal(Assets.SKIN_4));

    public SettingsMenu(Texture texture, MainMenuScreen mainMenu) {
        this.texture = texture;
        this.mainMenu = mainMenu;

        // uses the menus viewport so the box doesnt end up in a random spot
        stage = new Stage(mainMenu.stage.getViewport());
        skin = new Skin(Gdx.files.internal("uiskin.json"));
        textField = new TextField("", skin);

        stage.addActor(textField);

        selectEasy = new TextButton("Easy", UiStyles.button(titleFont));
        selectMedium = new TextButton("Medium", UiStyles.button(titleFont));
        selectHard = new TextButton("Hard", UiStyles.button(titleFont));

        Texture skin_1_but = new Texture(Gdx.files.internal(Assets.SKIN_1_BUTTON));
        Texture skin_2_but = new Texture(Gdx.files.internal(Assets.SKIN_2_BUTTON));
        Texture skin_3_but = new Texture(Gdx.files.internal(Assets.SKIN_3_BUTTON));
        Texture skin_4_but = new Texture(Gdx.files.internal(Assets.SKIN_4_BUTTON));

        skin_1_button = new ImageButton(new TextureRegionDrawable(new TextureRegion(skin_1_but)));
        skin_2_button = new ImageButton(new TextureRegionDrawable(new TextureRegion(skin_2_but)));
        skin_3_button = new ImageButton(new TextureRegionDrawable(new TextureRegion(skin_3_but)));
        skin_4_button = new ImageButton(new TextureRegionDrawable(new TextureRegion(skin_4_but)));

        int skin_button_width = 50;
        int skin_button_height = 50;

        skin_1_button.getImageCell().size(skin_button_width, skin_button_height);
        skin_2_button.getImageCell().size(skin_button_width, skin_button_height);
        skin_3_button.getImageCell().size(skin_button_width, skin_button_height);
        skin_4_button.getImageCell().size(skin_button_width, skin_button_height);


        skinTable = new Table();
        skinTable.add(skin_1_button).size(skin_button_width, skin_button_height).padBottom(5);
        skinTable.add(skin_2_button).size(skin_button_width, skin_button_height).padBottom(5);
        skinTable.row();
        skinTable.add(skin_3_button).size(skin_button_width, skin_button_height).padBottom(5);
        skinTable.add(skin_4_button).size(skin_button_width, skin_button_height).padBottom(5);

        difficultyTable = new Table();

        difficultyTable.add(selectEasy).width(150).height(40).padBottom(10);
        difficultyTable.row();
        difficultyTable.add(selectMedium).width(150).height(40).padBottom(10);
        difficultyTable.row();
        difficultyTable.add(selectHard).width(150).height(40);

        stage.addActor(skinTable);
        stage.addActor(difficultyTable);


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

        difficultyTable.setPosition(rightPageX + 75, pageTop -110);
        skinTable.setPosition(leftPageX +75, pageTop -150);

        layout.setText(titleFont, "Name", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop);
        float underTitle = pageTop - layout.height - 10f;

        textField.setPosition(leftPageX, underTitle - TEXT_BOX_HEIGHT);
        
        textField.setColor(TEXT_BOX_COLOR);
        textField.setSize(pageWidth, TEXT_BOX_HEIGHT);



        // otherwise the book draws over the box
        batch.flush();
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

        layout.setText(titleFont, "Difficulty", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, rightPageX, pageTop);
        layout.setText(titleFont, "Character", INK, pageWidth, Align.center, true);
        titleFont.draw(batch, layout, leftPageX, pageTop-65);
    }

    public void update(){

        String nameInput = textField.getText();
        Player.changeName(nameInput);

        textField.setTextFieldListener((textField,c)->{
            if (c=='\n'){
                stage.setKeyboardFocus(null);
            }
        });


        // Difficulty selection buttons
        selectEasy.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(GameSession.Difficulty.EASY);
                selectEasy.getLabel().setColor(Color.FIREBRICK);
                selectMedium.getLabel().setColor(Color.WHITE);
                selectHard.getLabel().setColor(Color.WHITE);
            }
        });

        selectMedium.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(GameSession.Difficulty.MEDIUM);
                selectEasy.getLabel().setColor(Color.WHITE);
                selectMedium.getLabel().setColor(Color.FIREBRICK);
                selectHard.getLabel().setColor(Color.WHITE);
            }
        });

        
        selectHard.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                GameSession.setDifficulty(GameSession.Difficulty.HARD);
                selectEasy.getLabel().setColor(Color.WHITE);
                selectMedium.getLabel().setColor(Color.WHITE);
                selectHard.getLabel().setColor(Color.FIREBRICK);
            }
        });

        // Skin selection buttons
        skin_1_button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Player.changeSkin(skin_1);
                Player.selectedSkin = 1;
                skin_1_button.getImage().setColor(Color.GOLD);
                skin_2_button.getImage().setColor(Color.WHITE);
                skin_3_button.getImage().setColor(Color.WHITE);
                skin_4_button.getImage().setColor(Color.WHITE);
            }
        });


        skin_2_button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Player.changeSkin(skin_2);
                Player.selectedSkin = 2;

                skin_1_button.getImage().setColor(Color.WHITE);
                skin_2_button.getImage().setColor(Color.GOLD);
                skin_3_button.getImage().setColor(Color.WHITE);
                skin_4_button.getImage().setColor(Color.WHITE);
            }
        });
        skin_3_button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Player.changeSkin(skin_3);
                Player.selectedSkin = 3;

                skin_1_button.getImage().setColor(Color.WHITE);
                skin_2_button.getImage().setColor(Color.WHITE);
                skin_3_button.getImage().setColor(Color.GOLD);
                skin_4_button.getImage().setColor(Color.WHITE);
            }
        });


        skin_4_button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Player.changeSkin(skin_4);
                Player.selectedSkin = 4;

                skin_1_button.getImage().setColor(Color.WHITE);
                skin_2_button.getImage().setColor(Color.WHITE);
                skin_3_button.getImage().setColor(Color.WHITE);
                skin_4_button.getImage().setColor(Color.GOLD);
            }
        });

    }

    public void dispose() {
        titleFont.dispose();
        stage.dispose();
        skin.dispose();
    }

    public TextButton getSelectEasy(){
        return selectEasy;
    }
    public TextButton getSelectMedium(){
        return selectMedium;
    }
    public TextButton getSelectHard(){
        return selectHard;
    }

}