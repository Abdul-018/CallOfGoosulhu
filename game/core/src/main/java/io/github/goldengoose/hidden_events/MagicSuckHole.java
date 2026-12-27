package io.github.goldengoose.hidden_events;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.lighting.GameLighting;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.GameWorld;
import io.github.goldengoose.world.Score;

public class MagicSuckHole extends HiddenEvent {
    static final float defW = 300f;
    static final float defH = defW/(float)Math.sqrt(2);
    final GameSession session;
    final GameWorld world;
    final MagicSuckHoleEntity hole;
    float age = 0f;
    static final Pixmap textureSheet = new Pixmap(Gdx.files.internal("magic_suck_hole.png"));
    static final Texture[] textures = makeTextures();
    static Texture[] makeTextures(){
        Texture[] output = {null,null,null,null,null,null,null,null};
        for (int i = 0; i < 8; i++) {
            Pixmap pixmap = new Pixmap(24,18,Pixmap.Format.RGBA8888);
            pixmap.drawPixmap(textureSheet, -i*24, 0);
            output[i] = new Texture(pixmap);
            pixmap.dispose();
        }
        return output;
    }
    public MagicSuckHole(float centerX, float centerY,GameSession sessionInput, GameWorld worldInput) {
        super("Magic Suck Hole Event", "The Hole Sucked Your Magic", centerX-defW/2, centerY-defH/2, defW, defH, 20f);
        session = sessionInput;
        hole = new MagicSuckHoleEntity(new Vector2(centerX,centerY));
        world = worldInput;
        world.addEntity(hole);
    }

    @Override
    protected void onStay(Entity entity, float deltaTime) {
        if (trigger()) {
            age = -20f;
            session.getAudio().play(Assets.SFX_REVERSE_WHOOSH, 0.5f ,0f);
            hole.Reveal();
            if (Score.get() >= 30){
                Score.add(-30);
            }else{
                Score.add(-Score.get());
            }
            session.lockSpells(5f);
        }
    }


    @Override
    protected void onUpdate(float deltaTime) {
        age += deltaTime;
        //System.out.println(session.getPlayer().getPosition().x+",  "+session.getPlayer().getPosition().y);
        if (canTrigger()){
            hole.setTexture(textures[(int)(age*3)%6]);
        }else{
            hole.setTexture(textures[((int)Math.abs(age*3))%2+6]);
        }
    }

    private class MagicSuckHoleEntity extends Entity {
        static final Color glowColor = new Color(162/255f,27/255f,230/255f,1f);
        Vector2 pos;
        boolean isRevealed = false;
        public MagicSuckHoleEntity(Vector2 worldPos){
            pos = worldPos;
            texture = textures[0];
        }
        @Override
        public void update(float deltaTime) {
        }

        public void Reveal(){
            isRevealed = true;
        }
        @Override
        public void render(SpriteBatch batch) {
            if (isRevealed){
                batch.draw(texture, pos.x-getWidth()*1.33333333333333333333333333333f/2, pos.y-getHeight()*1.33333333333333333333333333333f/2, getWidth()*1.33333333333333333333333333333f, getHeight()*1.33333333333333333333333333333f);
            }
        }

        @Override
        public float getWidth() {
            return 2*24f;
        }

        @Override
        public float getHeight() {
            return 2*18f;
        }
        

        @Override
        public void emitLight(GameLighting lighting) {
            if (isRevealed){
                lighting.addLight(pos.x, pos.y, 100, glowColor,((int)Math.abs(age*3)%2)/3f+1f/3f);
            }
        }
        @Override
        public float getSortY() {
            return pos.y+200;
        }
        public void setTexture(Texture textureInput) {
            texture = textureInput;
        }
    }    
}
