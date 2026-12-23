package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.spells.SpellTome;
import com.badlogic.gdx.utils.Align;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.ObjectiveSystem;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;

// New code
// When 'H' is pressed, a help overlay is displayed
// Overlay contains details about the different UI elements, alongside the current objective 
// An arrow overlay is drawn, which shows the direction to the objective
// The game pauses when the overlay is visible, and resumes when it's closed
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
    public void draw(SpriteBatch batch, Viewport hud, SpellTome tome) {
        update();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

        font.setColor(1,1,1,0.8f);
        subFont.setColor(1,1,1,0.8f);
        objectiveFont.setColor(1,0,0.25f,1f);

        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();


        objectiveFont.draw(batch, "OBJECTIVE: " + objective.toUpperCase(), (x*0.025f), (y*0.05f));

        // hud is in screen pixels so scale it to the stage
        float s = stage.getViewport().getWorldWidth() / hud.getWorldWidth();
        float width = stage.getViewport().getWorldWidth();
        float height = stage.getViewport().getWorldHeight();
        float pixel = Math.max(2, Math.round(hud.getWorldHeight() / Hud.HUD_SCALE)) * s;
        float margin = 3 * pixel;

        float timeX = margin + (Hourglass.WIDTH + 3) * pixel;
        font.draw(batch, "Time remaining", timeX, height - margin);
        subFont.draw(batch, "Escape before it runs out!", timeX, height - margin - font.getLineHeight());

        float ringY = height - margin - (PatienceRing.SIZE + 3) * pixel;
        font.draw(batch, "Patience meter", 0, ringY, width - margin, Align.right, false);
        subFont.draw(batch, "Don't let it run out!", 0, ringY - font.getLineHeight(), width - margin, Align.right, false);

        float invY = (23 + 50) * s + InventoryUi.HEIGHT * pixel + font.getLineHeight() + subFont.getLineHeight() * 2;
        font.draw(batch, "Inventory", margin, invY);
        subFont.draw(batch, "'Space' to cycle slots", margin, invY - font.getLineHeight());
        subFont.draw(batch, "'Right click' to use item", margin, invY - font.getLineHeight() - subFont.getLineHeight());

        float tomeRight = tome.getRight(hud) * s;
        float tomeY = (tome.getTop(hud) + (KeyCard.HEIGHT + 2) * tome.getPixel(hud)) * s + font.getLineHeight() + subFont.getLineHeight();
        font.draw(batch, "Spell Tome", 0, tomeY, tomeRight, Align.right, false);
        subFont.draw(batch, "'T' to read about spells", 0, tomeY - font.getLineHeight(), tomeRight, Align.right, false);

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
