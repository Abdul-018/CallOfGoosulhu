package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.ObjectiveSystem;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;

public class HelpOverlay {
    private final Stage stage;
    private final BitmapFont font = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 20);
    private final BitmapFont subFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 12);
    private final BitmapFont objectiveFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 20);


    //private final Table table = new Table();
    //private final GlyphLayout layout = new GlyphLayout();
    private final float x;
    private final float y;

    private String objective = ObjectiveSystem.getCurrentObjective(); 

    public HelpOverlay(Cog game, Viewport viewport) {
        stage = new Stage(new ExtendViewport(Utilities.UI_WIDTH, Utilities.UI_HEIGHT), game.batch);

        x = viewport.getWorldWidth();
        y = viewport.getWorldHeight();
    }

    public void setVisible(boolean visible) { stage.getRoot().setVisible(visible); }

    public Stage getStage() { return stage; }

    public void act(float delta) {
        stage.act(delta);
    }
    public void draw(SpriteBatch batch) {
        update();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

        font.setColor(1,1,1,0.8f);
        subFont.setColor(1,1,1,0.8f);
        objectiveFont.setColor(1,0,0.25f,1f);

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        

        objectiveFont.draw(batch, "OBJECTIVE: " + objective.toUpperCase(), (x*0.025f), (y*0.05f));

        font.draw(batch, "Time remaining", (x*0.12f), (y*0.95f));
        subFont.draw(batch, "Escape before it runs out!", (x*0.12f), (y*0.90f));
        
        font.draw(batch, "Patience meter", (x*1.05f), (y*0.76f));
        subFont.draw(batch, "Don't let it run out!", (x*1.05f), (y*0.71f));

        font.draw(batch, "Inventory", (x*0.025f), (y*0.31f));
        subFont.draw(batch, "'Space' to cycle slots", (x*0.025f), (y*0.27f));
        subFont.draw(batch, "'Right click' to use item", (x*0.025f), (y*0.24f));

        font.draw(batch, "Spell Tome", (x*0.95f), (y*0.35f));
        subFont.draw(batch, "'T' to read about spells", (x*0.95f), (y*0.30f));

        batch.end();

    }

    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }

    public void update(){
        if (ObjectiveSystem.getCurrentObjective() != ""){
            objective = ObjectiveSystem.getCurrentObjective();
        }
    }


    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}
