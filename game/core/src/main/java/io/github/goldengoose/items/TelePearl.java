package io.github.goldengoose.items;


import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.screen.GameScreen;
import io.github.goldengoose.world.CollisionMap;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.GameSession;
public class TelePearl{
    public static class TelePearlItem extends Item{
        public static final int PRICE = 80;
        GameSession session;
        public TelePearlItem(Vector2 worldPos, Inventory inventory, AudioManager audio, GameSession sessionInput) {
            super("TelePearlItem", "TelePearl", worldPos, sessionInput.getAssets().getTexture(Assets.PEARL_SHEET), inventory, audio);
            setArtBounds(2, 2, 27, 27);
            setPrice(PRICE);
            setEffect("BLINK 3S SAFE");
            session = sessionInput;
            setAnimation(loop(texture, 32, 32));
        }
        @Override
        public boolean use(Player player){
            session.getAudio().play(Assets.SFX_PEARL_THROW, 1f ,0f);
            session.getWorld().addEntity(new TelePearlEntity(GameScreen.getMouseWorldPositionStatic(), player, session, getAnimation()));
            return true;
        }
    } 
    public static class TelePearlEntity extends Entity{
        final Animation<TextureRegion> animation;
        static float travelSpeed = 300;
        static float travelHeight = 50;
        static final float SAFE_AFTER_LANDING = 3f;
        float age = 0;
        float travelTime = 0;
        Vector2 pos;
        Vector2 originalPos;
        Vector2 targetPos;
        boolean isBurnt = false;
        Player player;
        public GameSession session;

        public TelePearlEntity(Vector2 worldPos, Player playerInput,GameSession sessionInput, Animation<TextureRegion> animationInput){
            session = sessionInput;
            animation = animationInput;
            player = playerInput;
            Vector2 playerPos = player.getPosition();
            pos = new Vector2(playerPos.x ,playerPos.y);
            originalPos = new Vector2(playerPos.x ,playerPos.y);
            targetPos = worldPos;
            player = playerInput;
            travelTime = pos.dst(targetPos)/travelSpeed;
        }
        @Override
        public void update(float deltaTime){
            age += deltaTime;
            float mult = age/travelTime;
            float dx = targetPos.x*mult + originalPos.x*(1-mult) - pos.x;
            float dy = targetPos.y*mult + originalPos.y*(1-mult) - pos.y;
            if (moveBynCheck(dx, dy, player.getCollisionMap()) || mult>=1){
                session.getAudio().play(Assets.SFX_PEARL_LAND, 1f ,0f);
                player.setPosition(pos.x, pos.y);
                player.grantSafeTime(SAFE_AFTER_LANDING);
                isBurnt = true;
            }
        }  
        public boolean moveBynCheck(float dx, float dy, CollisionMap collision) {
            if (collision == null) {
                pos.add(dx, dy);
                return false;
            }
            pos.x += dx;
            pos.y += dy;
            if (collision.isBlocked(new Rectangle().set(pos.x + player.getWidth() * 0.25f, pos.y, player.getWidth() * 0.5f, 8f))){ pos.x -= dx; pos.y -= dy; return true;}
            return false;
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
            return 32;
        }

        @Override
        public float getHeight() {
            return 32;
        }

        @Override
        public void render(SpriteBatch batch) {
            float mult = age/travelTime;
            batch.draw(animation.getKeyFrame(Item.animTime()), pos.x-16+player.getWidth()/2, pos.y-16+player.getHeight()/2+travelHeight*4*(-mult*mult+mult), 32, 32);
        }
        
    }
} 
