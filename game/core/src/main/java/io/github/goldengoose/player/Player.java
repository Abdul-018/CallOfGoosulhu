package io.github.goldengoose.player;

import java.util.Arrays;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.items.Lantern;
import io.github.goldengoose.ui.PatienceRing;
import io.github.goldengoose.util.InputManager;
import io.github.goldengoose.world.CollisionMap;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.ui.MapOverlay;

/**
 * UR_AVATAR: "The player will control an avatar representing an undergraduate student" <br>
 * FR_MOVE_PLAYER: "The system shall move the avatar in eight directions via the keyboard" <br>
 *
 * The student the player controls. Walks in 8 directions with WASD using the Amelia sprite sheet.
 */
public class Player extends Entity {
    //------------
    // CONSTANTS
    //------------
    private static final float SPEED = 120f;
    private static final float MUD_SPEED = 90f;
    private static final float SOUL_BOOTS_MUD_SPEED = SPEED * 1.6f;
    private static final float SOUL_BOOTS_SPEED = SPEED * 1.25f;

    // Amelia frames are 16x32 on the sheet, drawn at double size to match our 32px tiles
    private static final int FRAME_WIDTH = 16;
    private static final int FRAME_HEIGHT = 32;
    private static final int DRAW_WIDTH = FRAME_WIDTH * 2;
    private static final int DRAW_HEIGHT = FRAME_HEIGHT * 2;

    // Rows on the sheet (row 0 is just still poses)
    private static final int IDLE_ROW = 1;
    private static final int WALK_ROW = 2;
    private static final int FRAMES_PER_DIRECTION = 6;
    private static final float IDLE_FRAME_TIME = 0.15f;
    private static final float WALK_FRAME_TIME = 0.1f;

    // Each row is 4 blocks of 6 frames, in this order
    private static final int FACING_RIGHT = 0;
    private static final int FACING_UP = 1;
    private static final int FACING_LEFT = 2;
    private static final int FACING_DOWN = 3;

    public static final int[] STEP_FRAMES = {1, 4};
    private static final float PULL_SPIN = 720f;
    public static final float TELEPORT_TIME = 0.35f;
    public static final float INVISIBLE_TIME = 10f;
    private static final float INVISIBLE_ALPHA = 0.5f;
    private static final Color HIDDEN_TINT = new Color(0.7f, 1f, 0.7f, 0.6f);
    // starts flashing this long before it wears off
    private static final float FLASH_TIME = 3f;
    private static final float SHIMMER_FRAME_TIME = 0.1f;
    //------------
    // END CONSTANTS
    //------------

    private final Vector2 velocity = new Vector2();
    private Animation<TextureRegion>[] idleAnimations;
    private Animation<TextureRegion>[] walkAnimations;
    private float stateTime = 0f;
    private int facing = FACING_DOWN;
    private boolean moving = false;

    private TextureRegion gooseSprite;
    private int hidingCount = 0;
    private boolean transformed = false;
    private boolean inMud = false;
    private boolean soulBoots = false;
    private float pulling = 0f;
    private float teleportTimer = 0f;
    private float speedBoostTimer = 0f;
    private float speedBoostDuration = 0f;
    private float speedMultiplier = 1f;
    private float invisibleTimer = 0f;
    private float safeTimer = 0f;
    private Animation<TextureRegion> invisibleShimmer;

    private CollisionMap collision;
    private AudioManager audio;
    private int lastFrameIndex = -1;

    public static String name;
    public static Texture skin = new Texture(Gdx.files.internal(Assets.SKIN_1)); // Default skin if no skin is selected
    public static int selectedSkin = 1;


    public Player(Assets assets, Texture texture){
        idleAnimations = createRowAnimations(skin, IDLE_ROW, IDLE_FRAME_TIME);
        walkAnimations = createRowAnimations(skin, WALK_ROW, WALK_FRAME_TIME);

        // Default name as new_player if no name is entered
        if (name == null || name.trim().isEmpty()) {
            name = "new_player";
        }

    }

    /**
     * Splits one row of the sheet into 4 looping animations, one for each way the player can face
     */
    @SuppressWarnings("unchecked")
    private static Animation<TextureRegion>[] createRowAnimations(Texture sheet, int row, float frameTime) {
        TextureRegion[] rowFrames = TextureRegion.split(sheet, FRAME_WIDTH, FRAME_HEIGHT)[row];
        Animation<TextureRegion>[] animations = new Animation[4];

        for (int direction = 0; direction < 4; direction++) {
            int start = direction * FRAMES_PER_DIRECTION;
            TextureRegion[] frames = Arrays.copyOfRange(rowFrames, start, start + FRAMES_PER_DIRECTION);
            animations[direction] = new Animation<>(frameTime, frames);
            animations[direction].setPlayMode(Animation.PlayMode.LOOP);
        }

        return animations;
    }

    /**
     * FR_TRANSFORM: "Turns avatar into goose for 10 seconds, making it invisible to other geese"
     * @param gooseTexture the goose texture to apply to the player
     */
    public void transformIntoGoose(Texture gooseTexture) {
        if (!transformed) {
            transformed = true;
            gooseSprite = new TextureRegion(gooseTexture, 0, 0, 24, 24);
        }
    }

    public boolean isTransformed() {
        return transformed;
    }

    public boolean isProtectedByLantern() {
        for (Lantern.LanternEntity e : Lantern.ActiveLanterns) {
            double d = Math.sqrt((position.x-e.getPos().x)*(position.x-e.getPos().x)+(position.y-e.getPos().y)*(position.y-e.getPos().y));
            if (d<=e.getRadius()/2) {
                PatienceRing.playerisProtected = true;
                return true;
            }
        }
        PatienceRing.playerisProtected = false;
        return false;
    }

    /**
     * FR_MUD: "Slow the avatar while in mud puddles unless boots equipped"
     * @param inMud in mud or not
     */
    public void setInMud(boolean inMud) {
        this.inMud = inMud;
    }

    public void setPulling(float pulling) {
        this.pulling = pulling;
    }

    public void setCollision(CollisionMap collision) { this.collision = collision; }
    public void setAudio(AudioManager audio) {this.audio = audio; }

    /**
     * Applies a temporary movement speed boost to the player.
     * @param multiplier speed factor (e.g. 1.35f for +35% speed)
     * @param duration duration of the boost in seconds
     */
    public void applySpeedBoost(float multiplier, float duration) {
        this.speedMultiplier = multiplier;
        this.speedBoostTimer = Math.max(this.speedBoostTimer, duration);
        this.speedBoostDuration = Math.max(this.speedBoostDuration, duration);
    }

    public boolean hasSpeedBoost() {
        return speedBoostTimer > 0f;
    }
    public float getSpeedBoostTimer() {
        return speedBoostTimer;
    }

    public float getSpeedBoostPercent() {
        if (speedBoostDuration <= 0f || speedBoostTimer <= 0f) return 0f;
        return Math.min(1f, speedBoostTimer / speedBoostDuration);
    }

    /**
     * FR_MUD: puts the soul boots on for the rest of the run: mud speeds the player up instead of slowing
     * them, and they walk a bit faster everywhere else too
     */
    public void equipSoulBoots() {
        soulBoots = true;


    }

    public boolean hasSoulBoots() {
        return soulBoots;
    }

    public void setInvisibleShimmer(Texture sheet) {
        invisibleShimmer = new Animation<>(SHIMMER_FRAME_TIME, TextureRegion.split(sheet, DRAW_WIDTH, DRAW_HEIGHT)[0]);
        invisibleShimmer.setPlayMode(Animation.PlayMode.LOOP);
    }

    @Override
    public void update(float deltaTime) {

        if (teleportTimer > 0f) teleportTimer = Math.max(0f, teleportTimer - deltaTime);
        if (speedBoostTimer > 0f) {
            speedBoostTimer = Math.max(0f, speedBoostTimer - deltaTime);
            if (speedBoostTimer == 0f) {
                speedMultiplier = 1f;
                speedBoostDuration = 0f;
            }
        }
        if (invisibleTimer > 0f) invisibleTimer = Math.max(0f, invisibleTimer - deltaTime);
        if (safeTimer > 0f) safeTimer = Math.max(0f, safeTimer - deltaTime);

        float mudSpeed = soulBoots ? SOUL_BOOTS_MUD_SPEED : MUD_SPEED;
        float walkSpeed = soulBoots ? SOUL_BOOTS_SPEED : SPEED;
        float baseSpeed = inMud ? mudSpeed : walkSpeed;
        float speed = baseSpeed * speedMultiplier;
        // cant walk about while ur teleporting
        if (isTeleporting()) velocity.setZero();
        else velocity.set(InputManager.getHorizontal(), InputManager.getVertical()).nor();
        moveBy(velocity.x * speed * deltaTime, velocity.y * speed * deltaTime, collision);

        moving = !velocity.isZero();
        if (moving) {
            facing = getFacing(velocity);
        }

        // Legs move slower in mud so the feet don't look like they're sliding (FR_MUD)
        stateTime += deltaTime * (speed / SPEED);
        updateFootsteps();
    }
    private void updateFootsteps() {
        if (audio == null || transformed || !moving) {
            lastFrameIndex = -1;
            return;
        }
        int frame = walkAnimations[facing].getKeyFrameIndex(stateTime);
        if (frame != lastFrameIndex) {
            lastFrameIndex = frame;
            for (int stepFrame : STEP_FRAMES) {
                if (frame == stepFrame) {
                    audio.playRandom(Assets.SFX_FOOTSTEPS, 0.6f, 0.15f);

                    if (isHidden()) {
                        audio.playRandom(Assets.SFX_GRASS_RUSTLE, 1f, 0.2f); // NEW
                    }
                    break;
                }
            }
        }
    }

    /**
     * Picks which way to face. On diagonals the side-on walk wins, as it looks the most natural
     */
    private int getFacing(Vector2 direction) {
        if (direction.x > 0f) return FACING_RIGHT;
        if (direction.x < 0f) return FACING_LEFT;
        return direction.y > 0f ? FACING_UP : FACING_DOWN;
    }

    @Override
    public void render(SpriteBatch batch) {
        boolean invisibleLook = startInvisibleLook(batch);
        if (!invisibleLook && isHidden()) {
            batch.setColor(HIDDEN_TINT);
        }
        if (transformed) {
            batch.draw(gooseSprite, position.x, position.y, 36f, 36f);
            if (invisibleLook) drawShimmer(batch, 36f, 36f, 1f, 0f);
            batch.setColor(Color.WHITE);
            return;
        }

        Animation<TextureRegion>[] animations = moving ? walkAnimations : idleAnimations;
        TextureRegion frame = animations[facing].getKeyFrame(stateTime);

        if (soulBoots){
            drawGlow(batch, frame);
        }

        float scale = 1f - pulling;
        batch.draw(frame, position.x, position.y, DRAW_WIDTH / 2f, DRAW_HEIGHT / 2f, DRAW_WIDTH, DRAW_HEIGHT,
            scale, scale, pulling * PULL_SPIN);
        if (invisibleLook) drawShimmer(batch, DRAW_WIDTH, DRAW_HEIGHT, scale, pulling * PULL_SPIN);
        batch.setColor(Color.WHITE);

        MapOverlay.x = position.x; // Update the map interface's player indicator
        MapOverlay.y = position.y;

    }

    // New code
    // Animation for the invisibility spell
    // tints the batch see through + purple while invisible, flashes back to normal near the end as a warning
    private boolean startInvisibleLook(SpriteBatch batch) {
        if (!isInvisible()) return false;

        if (invisibleTimer <= FLASH_TIME) {
            float period = invisibleTimer > 1f ? 0.25f : 0.125f;
            boolean showInvisible = ((int) (invisibleTimer / period)) % 2 == 0;
            if (!showInvisible) return false;
        }

        float alpha = INVISIBLE_ALPHA + 0.08f * MathUtils.sin(stateTime * 8f);
        batch.setColor(0.9f, 0.85f, 1f, alpha);
        return true;
    }

    private void drawShimmer(SpriteBatch batch, float width, float height, float scale, float rotation) {
        if (invisibleShimmer == null) return;
        batch.setColor(1f, 1f, 1f, 0.7f);
        batch.draw(invisibleShimmer.getKeyFrame(stateTime), position.x, position.y, width / 2f, height / 2f,
            width, height, scale, scale, rotation);
    }

    public void beginHiding() {
        hidingCount++;
    }

    public void endHiding() {
        if (hidingCount > 0) {
            hidingCount--;
        }
    }

    public boolean isHidden() {
        return hidingCount > 0;
    }

    /** starts the teleport, ur invulnerable and cant move till the white flash fades */
    public void beginTeleport() {
        teleportTimer = TELEPORT_TIME;
    }

    public void grantSafeTime(float seconds) {
        safeTimer = Math.max(safeTimer, seconds);
    }

    public boolean isSafe() {
        return safeTimer > 0f;
    }

    public boolean isTeleporting() {
        return teleportTimer > 0f;
    }

    public void goInvisible() {
        invisibleTimer = INVISIBLE_TIME;
    }

    public boolean isInvisible() {
        return invisibleTimer > 0f;
    }

    /** 1 right when u teleport, down to 0 once its done, used for the white flash */
    public float getTeleportProgress() {
        return teleportTimer / TELEPORT_TIME;
    }

    @Override
    public float getWidth() {
        return transformed ? gooseSprite.getRegionWidth() : DRAW_WIDTH;
    }

    @Override
    public float getHeight() {
        return transformed ? gooseSprite.getRegionHeight() : DRAW_HEIGHT;
    }

    public CollisionMap getCollisionMap(){
        return collision;
    }

    public static void changeName(String newName){
        name = newName;
    }

    public static void changeSkin(Texture newSkin){
        skin = newSkin;
    }

    private void drawGlow(SpriteBatch batch, TextureRegion frame){
        Color previousColor = batch.getColor().cpy();
        
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);

        batch.setColor(0.2f, 0.7f, 1f, 0.25f);

        float offset = 3f;
        float scale = 1f-pulling;

        for (int x = -1; x<=1;x++){
            for (int y = -1; y <= 1; y++){

                if (x == 0 && y==0) continue;

                batch.draw(
                    frame,
                    position.x + x * offset,
                    position.y + y * offset,
                    DRAW_WIDTH/2f,
                    DRAW_HEIGHT/2f,
                    DRAW_WIDTH,
                    DRAW_HEIGHT,
                    scale,
                    scale,
                    pulling*PULL_SPIN
                );
            }
        }

        batch.setBlendFunction(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        batch.setColor(previousColor);
    }
}