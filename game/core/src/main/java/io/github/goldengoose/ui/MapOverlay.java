package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.spells.SpellTome;
import com.badlogic.gdx.utils.Align;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.ObjectiveSystem;
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MapOverlay {

    private final Texture map;
    private final Viewport viewport;

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 36);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 12);

    private final Table table = new Table();
    private final Stage stage;

    private final Color fontColor;




    public MapOverlay(Cog game, Viewport viewport) {
        this.viewport = viewport;
        map = new Texture(Assets.MAP);

        stage = new Stage(new ExtendViewport(Utilities.UI_WIDTH, Utilities.UI_HEIGHT), game.batch);


        fontColor = new Color(157f/255f,136f/255f,94f/255f,1f);

        Label title = new Label("MAP", UiStyles.label(titleFont));
        title.getStyle().fontColor = fontColor;
        Label body = new Label("Press 'M' to resume", UiStyles.label(bodyFont));
        body.getStyle().fontColor = fontColor;

        table.setFillParent(true);
        table.top().left();
        table.pad(20);

        table.add(title).top().left();
        table.row();
        table.add(body).bottom().left();

        stage.addActor(table);

    }

    public void draw(SpriteBatch batch) {

        float screenWidth = viewport.getWorldWidth();
        float screenHeight = viewport.getWorldHeight();

        float scale = Math.min(screenWidth/map.getWidth(), screenHeight/map.getHeight());

        float width = map.getWidth()*scale;
        float height = map.getHeight()*scale;

        float x = (screenWidth-width) / 2f;
        float y = (screenHeight-height) /2f;


        
        batch.setProjectionMatrix(viewport.getCamera().combined);


        batch.begin();

        batch.draw(map, x, y, width, height);

        batch.end();

        stage.draw();
    
    }

    public void dispose() {
        map.dispose();
    }
}
