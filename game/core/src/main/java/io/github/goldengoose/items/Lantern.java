package io.github.goldengoose.items;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.lighting.GameLighting;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.GameSession;
public class Lantern{
    
    public static class LanternItem extends Item{
        public static final int PRICE = 70;
        static final float HEAL_AMOUNT = 0.25f;
        GameSession session;
        public LanternItem(Vector2 worldPos, Inventory inventory, AudioManager audio, GameSession sessionInput) {
            super("LanternItem", "Lantern", worldPos, sessionInput.getAssets().getTexture(Assets.LANTERN), inventory, audio);
            setArtBounds(8, 2, 16, 27);
            setPrice(PRICE);
            setEffect("HEAL AND GUARD");
            session = sessionInput;
            setAnimation(loop(session.getAssets().getTexture(Assets.LANTERN_SHEET), 32, 32));
        }
        @Override
        public boolean use(Player player){
            Vector2 playerPos = player.getPosition();
            Vector2 targetPos = new Vector2(playerPos.x + 14,playerPos.y);
            session.getPatienceSystem().restore(HEAL_AMOUNT);
            session.getWorld().addEntity(new LanternEntity(targetPos, player, session));
            return true;
        }
        
    } 
    public static class LanternEntity extends Entity{
        static float rad = 400;
        static final Color glowColor = new Color(245/255f,218/255f,165/255f,1f);
        final Animation<TextureRegion> animation;
        float remainingLifetime = 30;
        Vector2 pos;
        boolean isBurnt = false;
        Player player;
        public GameSession session;

        public LanternEntity(Vector2 worldPos, Player playerInput,GameSession sessionInput){
            session = sessionInput;
            pos = worldPos;
            player = playerInput;
            animation = Item.loop(session.getAssets().getTexture(Assets.LANTERN_WORLD_SHEET), 14, 25);
            ActiveLanterns.add(this);
        }
        @Override
        public void update(float deltaTime){
            remainingLifetime -= deltaTime;
            if (remainingLifetime < 0) {
                int index = ActiveLanterns.indexOf(this);
                ActiveLanterns.remove(index);
                isBurnt = true;
            }
        }        
        public Vector2 getPos(){
            return pos;
        }
        @Override
        public boolean isExpired() {
            return isBurnt;
        }

        @Override
        public float getWidth() {
            return 14;
        }

        public float getRadius() {
            return rad;
        }
        @Override
        public float getHeight() {
            return 25;
        }
        @Override
        public float getSortY() {
            return pos.y;
        }
        @Override
        public void emitLight(GameLighting lighting) {
            double d = Math.sqrt((player.getPosition().x-pos.x)*(player.getPosition().x-pos.x)+(player.getPosition().y-pos.y)*(player.getPosition().y-pos.y));
            float glowMult = 0.75f + (float)Math.sin((double)remainingLifetime*2*Math.PI/5)/4;
            if (d <= rad/2){
                lighting.addLight(pos.x, pos.y, rad, glowColor,glowMult);
            }else{
                lighting.addLight(pos.x, pos.y, rad, glowColor, 0.5f*glowMult);
            }
        }

        @Override
        public void render(SpriteBatch batch) {
            batch.draw(animation.getKeyFrame(Item.animTime()), pos.x-7*1.33333333333333333333333333333f, pos.y-12.5f*1.33333333333333333333333333333f, 14*1.33333333333333333333333333333f, 25*1.33333333f);
        }
        
    }
    public static ArrayList<LanternEntity> ActiveLanterns = new ArrayList<>();
} 


