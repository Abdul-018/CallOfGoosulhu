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
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.ObjectiveSystem;
import io.github.goldengoose.world.GameSession.Difficulty;

import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Circle;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.utils.ShapeCache;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goldengoose.world.GameSession;

public class MapOverlay {

    private final Texture map;
    private final Viewport viewport;

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 36);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 12);

    private final Table table = new Table();
    private final Stage stage;

    private final Color fontColor;

    public static  float x;
    public static float y;

    private final Circle playerIndicator;
    private final Circle keycardZone;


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


        playerIndicator = new Circle();
        keycardZone = new Circle();
        
        keycardZone.setRadius(20*GameSession.difficulty_multiplier);
        playerIndicator.setRadius(10);
    }

    public void draw(SpriteBatch batch) {
        update();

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


        ShapeRenderer shapeRenderer = new ShapeRenderer();
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);        

        float newX = (playerIndicator.x * scale)+100;
        float newY = (playerIndicator.y * scale)-120;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.circle(newX,newY,10);
        shapeRenderer.end();

        Gdx.gl.glLineWidth(10f);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.circle(700,550,GameSession.difficulty_multiplier*150);
        shapeRenderer.end();

    }

    public void update(){
        playerIndicator.setPosition(x,y);
    }



    public void dispose() {
        map.dispose();
    }
}
