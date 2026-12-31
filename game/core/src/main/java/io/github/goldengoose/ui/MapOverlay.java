package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.ObjectiveSystem;

import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Circle;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.goldengoose.player.Player;
import com.badlogic.gdx.graphics.GL20;

//New code!

/**
 * The Map Overlay, triggered by 'M' opens a menu showing the entire game map. Opening the map pauses the game.
 * The player position is shown on the map, updating when the menu is opened.
 * The current objective is marked by an area radius, showing the rough position of where the player needs to go.
 * The radius of the objective area indicator increases with difficulty.
 * The controls and key are displayed on the side of the map.
 * When you enter a building, the relevant map is displayed.
 */

public class MapOverlay {

    private final Texture MAP = new Texture(Assets.MAP);
    private final Texture IAN_WAND = new Texture(Assets.IAN_WAND_INTERIOR);
    private final Texture RON_COOKE = new Texture(Assets.RON_COOKE_INTERIOR);

    private final Viewport viewport;

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 36);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 16);

    private final Table table = new Table();
    private final Stage stage;

    private final float OPACITY = 0.4f;

    private final Color FONT_COLOR = new Color(157f/255f,136f/255f,94f/255f,1f);
    private final Color KEYCARD_COLOR = new Color(255/255f,255/255f,255/255f,OPACITY);
    private final Color MAGNETISER_COLOR = new Color(52/255f,182/255f,224/255f,OPACITY);
    private final Color PORTAL_COLOR = new Color(190/255f,95/255f,204/255f,OPACITY);
    private final Color PLAYER_COLOR = new Color(1f,0f,0f,0.75f);

    public static  float x;
    public static float y;

    private float indicatorX;
    private float indicatorY;

    private final Circle playerIndicator;
    private final Circle objectiveZone;

    private int phase = 1;

    private Label title;
    private Label body;
    private Label playerText;
    private Label keycardText;
    private Label magnetiserText;
    private Label portalText;

    private final ShapeRenderer shapeRenderer = new ShapeRenderer();

    public MapOverlay(Cog game, Viewport viewport) {
        this.viewport = viewport;

        stage = new Stage(new ExtendViewport(Utilities.UI_WIDTH, Utilities.UI_HEIGHT), game.batch);

        playerIndicator = new Circle();
        objectiveZone = new Circle();
        
        objectiveZone.setRadius(20*GameSession.difficulty_multiplier);
        playerIndicator.setRadius(10);

        title = new Label("MAP", UiStyles.label(titleFont));
        title.getStyle().fontColor = FONT_COLOR;
        body = new Label("Press 'M' to\nresume", UiStyles.label(bodyFont));
        body.getStyle().fontColor = FONT_COLOR;
        playerText = new Label(Player.name, UiStyles.label(bodyFont));
        playerText.getStyle().fontColor = PLAYER_COLOR;

        keycardText = new Label("Locate the\nKeycard", UiStyles.label(bodyFont));
        keycardText.getStyle().fontColor = KEYCARD_COLOR;
        magnetiserText = new Label("Locate the\nKeycard\nMagnetiser", UiStyles.label(bodyFont));
        magnetiserText.getStyle().fontColor = MAGNETISER_COLOR;
        portalText = new Label("Locate the\nExit Portal", UiStyles.label(bodyFont));
        portalText.getStyle().fontColor = PORTAL_COLOR;

        table.setFillParent(true);
        table.top().left();
        table.pad(20);
    }

    public void draw(SpriteBatch batch, String currentArea) {
        update();
        table.clear();
        table.add(title).top().left().spaceBottom(50);
        table.row();
        table.add(playerText).top().left().spaceBottom(20);
        table.row();

        switch (phase) {
            case 1:
                table.add(keycardText).top().left();
                break;
            case 2:
                table.add(magnetiserText).top().left();
                break;
            case 3:
                table.add(portalText).top().left();
                break;
        }
        table.row();
        table.add(body).expand().bottom().left();

        stage.addActor(table);

        float screenWidth = viewport.getWorldWidth();
        float screenHeight = viewport.getWorldHeight();
        float scale = 1;

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined); 
        
        if (currentArea.equals("Outside_campus_cthulhu_props")){ // Outside
            scale = Math.min(screenWidth/MAP.getWidth(), screenHeight/MAP.getHeight());

            float width = MAP.getWidth()*scale;
            float height = MAP.getHeight()*scale;
        
            float x = (screenWidth-width) / 2f;
            float y = (screenHeight-height) /2f;
            float newX = x+ ((playerIndicator.x-325)* scale);
            float newY = y+ ((playerIndicator.y -325) * scale);


            batch.setProjectionMatrix(viewport.getCamera().combined);
            batch.begin();
            batch.draw(MAP, x, y, width, height);
            batch.end();
            stage.draw();

            float keycardX = x+ ((1250)* scale); 
            float keycardY = y+ ((1550)* scale); 

            float magnetiserX = x+ ((1400)* scale);
            float magnetiserY = y+ ((1100)* scale); 

            float portalX = x+ ((700)* scale);
            float portalY = y+ ((1000)* scale);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(PLAYER_COLOR);
            shapeRenderer.circle(newX,newY,10);
            shapeRenderer.end();


            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

            switch (phase) {
                case 1:
                    indicatorX = keycardX;
                    indicatorY = keycardY;
                    shapeRenderer.setColor(KEYCARD_COLOR);
                    break;
                case 2:
                    indicatorX = magnetiserX;
                    indicatorY = magnetiserY;
                    shapeRenderer.setColor(MAGNETISER_COLOR);
                    break;
                case 3:
                    indicatorX = portalX;
                    indicatorY = portalY;
                    shapeRenderer.setColor(PORTAL_COLOR);
                    break;
            }
                
            shapeRenderer.circle(indicatorX,indicatorY,GameSession.difficulty_multiplier*150);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);

        }else if (currentArea.equals("Ian_Wand_Interior_MAIN")){ // Ian Wand
            scale = 1.06f* Math.min(screenWidth/IAN_WAND.getWidth(), screenHeight/IAN_WAND.getHeight());

            float width = IAN_WAND.getWidth()*scale;
            float height = IAN_WAND.getHeight()*scale;

            float x = (screenWidth-width) / 2f;
            float y = (screenHeight-height) /2f;

            float newX = x+ ((playerIndicator.x+10)* scale);
            float newY = y+ ((playerIndicator.y+10) * scale);

            batch.setProjectionMatrix(viewport.getCamera().combined);
            batch.begin();
            batch.draw(IAN_WAND, x, y, width, height);
            batch.end();
            stage.draw();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(PLAYER_COLOR);
            shapeRenderer.circle(newX,newY,10);
            shapeRenderer.end();

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(PLAYER_COLOR);
            shapeRenderer.circle(newX,newY,10);
            shapeRenderer.end();

        
            if (phase == 3 && GameSession.getDifficulty() == GameSession.Difficulty.EASY){
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

                float portalX = x+ ((900)* scale);
                float portalY = y+ ((900)* scale); 

                shapeRenderer.setColor(PORTAL_COLOR);
                shapeRenderer.circle(portalX,portalY,100);
                shapeRenderer.end();
            }


        }else if (currentArea.equals("Ron_Cooke_Interior_MAIN")){ // Ron Cooke
            scale = 0.85f* Math.min(screenWidth/RON_COOKE.getWidth(), screenHeight/RON_COOKE.getHeight());

            float width = RON_COOKE.getWidth()*scale;
            float height = RON_COOKE.getHeight()*scale;

            float x = 1.9f* (screenWidth-width) / 2f;
            float y = (screenHeight-height) /2f;
            float newX = x+ ((playerIndicator.x+20)* scale);
            float newY = y+ ((playerIndicator.y+10) * scale);

            batch.setProjectionMatrix(viewport.getCamera().combined);
            batch.begin();
            batch.draw(RON_COOKE, x, y, width, height);
            batch.end();
            stage.draw(); 

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(PLAYER_COLOR);
            shapeRenderer.circle(newX,newY,10);
            shapeRenderer.end();

            if (phase == 2 && GameSession.getDifficulty() == GameSession.Difficulty.EASY){
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

                float magnetiserX = x+ ((200)* scale);
                float magnetiserY = y+ ((800)* scale);

                shapeRenderer.setColor(MAGNETISER_COLOR);
                shapeRenderer.circle(magnetiserX,magnetiserY,100);
                shapeRenderer.end();
            }
            
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

    }

    public void update(){
        playerIndicator.setPosition(x,y);
        phase = ObjectiveSystem.getPhase();


    }

    public void dispose() {
        MAP.dispose();
        RON_COOKE.dispose();
        IAN_WAND.dispose();
        shapeRenderer.dispose();
    }
}
