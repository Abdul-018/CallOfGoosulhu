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
import com.badlogic.gdx.graphics.Texture;
import io.github.goldengoose.assets.Assets;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MapOverlay {

    private final Texture map;
    private final Viewport viewport;

    public MapOverlay(Cog game, Viewport viewport) {
        this.viewport = viewport;
        map = new Texture(Assets.MAP);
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
    
    }

    public void dispose() {
        map.dispose();
    }
}
