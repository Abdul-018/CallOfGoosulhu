package io.github.goldengoose.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.ui.UiStyles;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Leaderboard;
import io.github.goldengoose.world.Score;
import com.badlogic.gdx.utils.Array;

/**
 * Last screen after the end cutscene. Shows the win or lose message with Play Again and Menu buttons.
 */
public class GameOverScreen implements Screen {

    private final Cog game;
    private final boolean won;
    private Stage stage;
    private BitmapFont font;
    private BitmapFont smallFont;
    private Skin skin;
    private Label board;
    private TextField nameField;
    private TextButton submit;
    private int finalScore;
    private boolean submitted = false;

    public GameOverScreen(Cog game, boolean won) {
        this.game = game;
        this.won = won;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport(), game.batch);
        Gdx.input.setInputProcessor(stage);

        font = Utilities.createFont(CogFonts.UNCIALANTIQUA, 64);
        smallFont = Utilities.createFont(CogFonts.UNCIALANTIQUA, 32);

        String message = won ? "Congratulations, you won!\nThanks for playing!" : "Better Luck Next Time";

        Label title = new Label(message, UiStyles.label(font));
        title.setAlignment(Align.center);

        Label yourScore = new Label("Your score: " + Score.get(), UiStyles.label(smallFont));

        finalScore = Score.get();

        // New code
        // Name entry for the global leaderboard
        board = new Label("Global Leaderboard\nLoading...", UiStyles.label(smallFont));
        board.setAlignment(Align.center);
        Leaderboard.fetchTop((entries, online) -> {
            if (!submitted) showBoard(entries, online);
        });

        skin = new Skin(Gdx.files.internal("uiskin.json"));
        TextField.TextFieldStyle nameStyle = new TextField.TextFieldStyle(skin.get(TextField.TextFieldStyle.class));
        nameStyle.font = smallFont;
        nameField = new TextField(Player.name == null ? "" : Player.name, nameStyle);
        nameField.setMaxLength(16);
        nameField.setTextFieldListener((field, c) -> {
            if (c == '\n' || c == '\r') submitScore();
        });

        submit = new TextButton("SUBMIT", UiStyles.button(smallFont));
        submit.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                submitScore();
            }
        });
        TextButton playAgain = new TextButton("PLAY AGAIN", UiStyles.button(font));
        TextButton menu = new TextButton("MENU", UiStyles.button(font));

        playAgain.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                submitScore();
                game.changeScreen(new GameScreen(game));
            }
        });

        menu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                submitScore();
                game.changeScreen(new MainMenuScreen(game));
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.add(title).padBottom(30).colspan(2);
        table.row();
        table.add(yourScore).padBottom(20).colspan(2);
        table.row();
        table.add(board).padBottom(20).colspan(2);
        table.row();
        table.add(nameField).width(400).padRight(20).padBottom(40);
        table.add(submit).padBottom(40);
        table.row();
        table.add(playAgain).padRight(20);
        table.add(menu);

        stage.addActor(table);
    }

    // only sends once, leaving without pressing submit still saves it
    private void submitScore() {
        if (submitted) return;
        submitted = true;

        String name = nameField.getText();
        Player.changeName(name);
        nameField.setDisabled(true);
        submit.setDisabled(true);
        submit.setText("SAVED");
        board.setText("Global Leaderboard\nSaving...");
        Leaderboard.submitAndFetch(name, finalScore, this::showBoard);
    }

    private void showBoard(Array<Leaderboard.Entry> entries, boolean online) {
        String boardText = online ? "Global Leaderboard" : "Leaderboard (not connected)";
        int shown = Math.min(5, entries.size);
        for (int i = 0; i < shown; i++) {
            boardText += "\n" + (i + 1) + ". " + entries.get(i).name + "  -  " + entries.get(i).score;
        }
        board.setText(boardText);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(new Color(0f, 0f, 0f, 0.5f));
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
        smallFont.dispose();
        skin.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
