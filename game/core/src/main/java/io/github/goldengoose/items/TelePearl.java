package io.github.goldengoose.items;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
    static final Pixmap textureSheet = new Pixmap(Gdx.files.internal("pearl_idle_sheet.png"));
    static final Texture[] textures = makeTextures();
    static Texture[] makeTextures(){
        Texture[] output = {null,null,null,null,null,null};
        for (int i = 0; i < 6; i++) {
            Pixmap pixmap = new Pixmap(32,32,Pixmap.Format.RGBA8888);
            pixmap.drawPixmap(textureSheet, -i*32, 0);
            output[i] = new Texture(pixmap);
            pixmap.dispose();
        }
        return output;
    }
    public static class TelePearlItem extends Item{
        public static final int PRICE = 80;
        GameSession session;
        float age = 0;
        public TelePearlItem(Vector2 worldPos, Inventory inventory, AudioManager audio, GameSession sessionInput) {
            super("TelePearlItem", "TelePearl", worldPos, textures[0], inventory, audio);
            setArtBounds(2, 2, 27, 27);
            setPrice(PRICE);
            setEffect("BLINK 3S SAFE");
            session = sessionInput;
        }
        @Override
        public boolean use(Player player){
            session.getAudio().play(Assets.SFX_PEARL_THROW, 1f ,0f);
            session.getWorld().addEntity(new TelePearlEntity(GameScreen.getMouseWorldPositionStatic(), player, session));
            return true;
        }
        @Override
        public void update(float deltaTime) {
            super.update(deltaTime);
            age += deltaTime;
            if (age %2.5 >1.5f){
                setTexture(textures[(int)((6*(age%2.5-1.5)+1)%6)]);
            }
        }   
        
    } 
    public static class TelePearlEntity extends Entity{
        static final Texture entityTexture = textures[0];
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

        public TelePearlEntity(Vector2 worldPos, Player playerInput,GameSession sessionInput){
            session = sessionInput;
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
            batch.draw(entityTexture, pos.x-16+player.getWidth()/2, pos.y-16+player.getHeight()/2+travelHeight*4*(-mult*mult+mult), 32, 32);
        }
        
    }
} 
