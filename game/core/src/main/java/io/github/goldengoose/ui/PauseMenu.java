package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.screen.MainMenuScreen;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.GameSession;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import static io.github.goldengoose.assets.Assets.TUT_BUTTON;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;


/**
 * UR_PAUSE_GAME, FR_PAUSE: "Player can pause the game at any time and game starts paused"
 *
 * The pause menu (P or Esc), with Quit to Menu, Quit to Desktop and the tutorial book.
 */
public class PauseMenu {
    private final Stage stage;
    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 36);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final BitmapFont buttonFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final BitmapFont duckFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 12);


    private final Table table = new Table();

    private TutMenu tutMenu;
    private boolean tutorialOpen = false;

    private Actor tutorialActor;
    private Table tutorialControls;

    public PauseMenu(Cog game) {
        stage = new Stage(new ExtendViewport(Utilities.UI_WIDTH, Utilities.UI_HEIGHT), game.batch);

        Label title = new Label("PAUSED", UiStyles.label(titleFont));
        Label line = new Label("'P' or 'ESC' to resume", UiStyles.label(bodyFont));

        TextButton quitMenu = new TextButton("MAIN MENU", UiStyles.button(buttonFont));
        quitMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.changeScreen(new MainMenuScreen(game));
            }
        });

        TextButton quitDesktop = new TextButton("QUIT GAME", UiStyles.button(buttonFont));
        quitDesktop.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        table.setFillParent(true);
        table.add(title).padTop(0).colspan(2).center();
        table.row();
        table.add(line).padBottom(50).colspan(2).center();
        table.row();
        table.add(quitMenu).padRight(20);
        table.add(quitDesktop).padLeft(20);

        Texture emptyTomeTexture = new Texture(Gdx.files.internal(Assets.SPELL_TOME_EMPTY));

        tutMenu = new TutMenu(emptyTomeTexture, game.assets);
        tutorialActor = new Actor() {
            @Override
            public void draw(Batch batch, float parentAlpha) {
                tutMenu.draw((SpriteBatch) batch, stage.getViewport());
            }
        };

        tutorialActor.setVisible(false);
        stage.addActor(tutorialActor);

        Texture tutTexture = new Texture(Gdx.files.internal(TUT_BUTTON));

        ImageButton tutButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(tutTexture)));

        Texture chosenTexture;

        if (GameSession.difficulty == GameSession.Difficulty.EASY){
            chosenTexture = new Texture(Assets.EASY_DIFFICULTY_ICON);
        }else if (GameSession.difficulty == GameSession.Difficulty.MEDIUM){
            chosenTexture = new Texture(Assets.MEDIUM_DIFFICULTY_ICON);
        }else{
            chosenTexture = new Texture(Assets.HARD_DIFFICULTY_ICON);
        }

        ImageButton diffButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(chosenTexture)));
        diffButton.getImageCell().size(110,110);

        tutButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                tutorialOpen = true;
                tutMenu.setOpen(true);
                table.setVisible(false);
                tutorialActor.setVisible(true);
                tutorialControls.setVisible(true);
                tutButton.setVisible(false);
            }
        });

        diffButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Label.LabelStyle style = new Label.LabelStyle();
                style.font = duckFont;
                
                Label duckMessage = new Label("Long boi says 'quack!'", style);
                stage.addActor(duckMessage);
                duckMessage.setPosition(650,460);
                duckMessage.addAction(Actions.sequence(Actions.delay(2f), Actions.removeActor()));
            }
        });

        table.row();
        table.row();
        stage.addActor(table);
        tutButton.setSize(120, 120);
        tutButton.setPosition((stage.getViewport().getWorldWidth())/2.4f, 0);

        diffButton.setSize(110, 110);
        diffButton.setPosition(640, 360);
        stage.addActor(tutButton);
        stage.addActor(diffButton);

        TextButton backButton = new TextButton("BACK", UiStyles.button(buttonFont));
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                tutorialOpen = false;
                tutMenu.setOpen(false);
                tutorialActor.setVisible(false);
                tutorialControls.setVisible(false);
                table.setVisible(true);
                tutButton.setVisible(true);
            }
        });

        tutorialControls = new Table();
        tutorialControls.setFillParent(true);
        tutorialControls.bottom();
        tutorialControls.add(backButton).padBottom(20);
        tutorialControls.setVisible(false);

        stage.addActor(tutorialControls);
    }

    public boolean isTutorialOpen() { return tutorialOpen; }

    public void setVisible(boolean visible) { stage.getRoot().setVisible(visible); }

    public void closeTutorial() {
        tutorialOpen = false;
        tutMenu.setOpen(false);
        tutorialActor.setVisible(false);
        tutorialControls.setVisible(false);
        table.setVisible(true);
    }

    public Stage getStage() { return stage; }

    public void act(float delta) {
        stage.act(delta);
        if (tutorialOpen) {
            stage.getRoot().fire(new com.badlogic.gdx.scenes.scene2d.Event());
        }
    }
    public void draw() { stage.draw(); }

    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }

    public void dispose() {
        stage.dispose();
        titleFont.dispose();
        buttonFont.dispose();
    }
}
