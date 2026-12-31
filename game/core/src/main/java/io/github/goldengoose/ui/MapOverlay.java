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
import io.github.goldengoose.player.Player;
import com.badlogic.gdx.graphics.GL20;

public class MapOverlay {

    private final Texture map;
    private final Viewport viewport;

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 36);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 16);

    private final Table table = new Table();
    private final Stage stage;

    private final Color fontColor;
    private final Color keycardColor;
    private final Color magnetiserColor;
    private final Color portalColor;
    private final Color playerColor;

    public static  float x;
    public static float y;

    private float indicatorX;
    private float indicatorY;

    private final Circle playerIndicator;
    private final Circle objectiveZone;

    private final float OPACITY = 0.4f;

    private int phase = 1;


    public MapOverlay(Cog game, Viewport viewport) {
        this.viewport = viewport;
        map = new Texture(Assets.MAP);

        stage = new Stage(new ExtendViewport(Utilities.UI_WIDTH, Utilities.UI_HEIGHT), game.batch);


        fontColor = new Color(157f/255f,136f/255f,94f/255f,1f);
        keycardColor = new Color(255/255f,255/255f,255/255f,OPACITY);
        magnetiserColor = new Color(52/255f,182/255f,224/255f,OPACITY);
        portalColor = new Color(190/255f,95/255f,204/255f,OPACITY);
        playerColor = new Color(1f,0f,0f,0.75f);


        playerIndicator = new Circle();
        objectiveZone = new Circle();
        
        objectiveZone.setRadius(20*GameSession.difficulty_multiplier);
        playerIndicator.setRadius(10);
    }

    public void draw(SpriteBatch batch) {
        update();
        table.clear();

        Label title = new Label("MAP", UiStyles.label(titleFont));
        title.getStyle().fontColor = fontColor;
        Label body = new Label("Press 'M' to\nresume", UiStyles.label(bodyFont));
        body.getStyle().fontColor = fontColor;

        table.setFillParent(true);
        table.top().left();
        table.pad(20);

        table.add(title).top().left().spaceBottom(50);
        table.row();
    
        Label playerText = new Label(Player.name, UiStyles.label(bodyFont));
        playerText.getStyle().fontColor = playerColor;
        table.add(playerText).top().left().spaceBottom(20);
        table.row();

        switch (phase) {
            case 1:
                Label keycardText = new Label("Locate the\nKeycard", UiStyles.label(bodyFont));
                keycardText.getStyle().fontColor = keycardColor;
                table.add(keycardText).top().left();
                break;
        
            case 2:
                Label magnetiserText = new Label("Locate the\nKeycard\nMagnetiser", UiStyles.label(bodyFont));
                magnetiserText.getStyle().fontColor = magnetiserColor;
                table.add(magnetiserText).top().left();
                break;

            case 3:
                Label portalText = new Label("Locate the\nExit Portal", UiStyles.label(bodyFont));
                portalText.getStyle().fontColor = portalColor;
                table.add(portalText).top().left();
                break;
        }
        
        table.row();
        table.add(body).expand().bottom().left();

        stage.addActor(table);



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
        
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        float newX = x+ ((playerIndicator.x-325)* scale);
        float newY = y+ ((playerIndicator.y -325) * scale);

        float keycardX = x+ ((1250)* scale); 
        float keycardY = y+ ((1550)* scale); 

        float magnetiserX = x+ ((1400)* scale);
        float magnetiserY = y+ ((1100)* scale); 

        float portalX = x+ ((700)* scale);
        float portalY = y+ ((1000)* scale);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(playerColor);
        shapeRenderer.circle(newX,newY,10);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        switch (phase) {
            case 1:
                indicatorX = keycardX;
                indicatorY = keycardY;
                shapeRenderer.setColor(keycardColor);
                break;
            case 2:
                indicatorX = magnetiserX;
                indicatorY = magnetiserY;
                shapeRenderer.setColor(magnetiserColor);
                break;
            case 3:
                indicatorX = portalX;
                indicatorY = portalY;
                shapeRenderer.setColor(portalColor);
                break;
        }
            
        
        shapeRenderer.circle(indicatorX,indicatorY,GameSession.difficulty_multiplier*150);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

    }

    public void update(){
        playerIndicator.setPosition(x,y);
        phase = ObjectiveSystem.getPhase();
        System.out.println(phase);
    }



    public void dispose() {
        map.dispose();
    }
}
