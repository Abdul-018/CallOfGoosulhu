package io.github.goldengoose.goose;


import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Achievements;
import io.github.goldengoose.world.CollisionMap;
import io.github.goldengoose.world.Entity;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.Score;

/**
 * Cthulhu goose on the map. Draws its walking and running animations. Where it goes and what it does
 * is decided by GooseAI.
 */
public class Goose extends Entity {
    //------------
    // CONSTANTS
    //------------

    // For the "?" that appears above a confused goose AND the "!" that appears above alerted geese
    private static TextureRegion alertIcon;
    private static TextureRegion confusedIcon;
    private static float ICON_GAP = 2f;
    private static final float ICON_BOB = 1.5f;
    private static final float ICON_POP_SECONDS = 0.15f;
    private static final float ICON_FADE_SECONDS = 0.3f;
    private static final float ICON_SCALE = 1.5f;

    public static void setAlertIcon(TextureRegion region){
        alertIcon = region;
    }

    public static void setConfusedIcon(TextureRegion region){
        confusedIcon = region;
    }

    // New code
    // halo for purified geese
    private static Animation<TextureRegion> halo;
    private static final int HALO_WIDTH = 10;
    private static final int HALO_HEIGHT = 6;
    private static final float HALO_FRAME_TIME = 0.15f;

    // how far down the head is on each frame
    private static final int[][] WALK_HEAD_TOP = {{4,3,5,4,3,5}, {4,3,6,4,3,6}, {4,3,6,4,3,6}};
    private static final int[][] RUN_HEAD_TOP  = {{7,5,8,6,6,7}, {7,5,9,6,6,8}, {7,5,8,6,6,7}};
    // where the head is sideways for each row
    private static final float[] WALK_HEAD_X = {11.5f, 11f, 16.5f};
    private static final float[] RUN_HEAD_X  = {11.5f, 11f, 19.5f};

    public static void setHalo(Texture sheet){
        halo = new Animation<>(HALO_FRAME_TIME, TextureRegion.split(sheet, HALO_WIDTH, HALO_HEIGHT)[0]);
        halo.setPlayMode(Animation.PlayMode.LOOP);
    }

    // Size of each frame
    private static final int SOURCE_SIZE = 24;
    // Size to draw them, slightly larger to reduce mixelation
    private static final float DRAW_SIZE = 36f;
    private static final float WALK_FRAME_TIME = 0.12f;
    private static final float RUN_FRAME_TIME = 0.08f;

    private static final int ROW_FRONT = 0;
    private static final int ROW_BACK = 1;
    private static final int ROW_SIDE = 2;
    //------------
    // END CONSTANTS
    //------------

    private final GooseAI gooseAI = new GooseAI(this);
    private final Player player;
    private final CollisionMap collision;

    private AudioManager audio;
    private float trappedTimer = 0f;
    private boolean purified = false;
    // own timer so the halo still bobs when its stood still
    private float haloTime = 0f;

    private final Animation<TextureRegion>[] walkAnimations;
    private final Animation<TextureRegion>[] runAnimations;
    private final Animation<TextureRegion>[] corruptedWalkAnimations;
    private final Animation<TextureRegion>[] corruptedRunAnimations;
    private final Animation<TextureRegion>[] enragedWalkAnimations;
    private final Animation<TextureRegion>[] enragedRunAnimations;

    private boolean corrupted = false;
    private boolean enraged = false;
    private Runnable onDisplaced;
    private final Animation<TextureRegion>[] friendlyWalkAnimations;
    private final Animation<TextureRegion>[] friendlyRunAnimations;

    private float stateTime = 0f;

    public Goose(Player player, Vector2 position, CollisionMap collision, Assets assets) {
        walkAnimations = Utilities.createAnimations(assets.getTexture(Assets.GOOSE_WALK), WALK_FRAME_TIME, SOURCE_SIZE);
        runAnimations = Utilities.createAnimations(assets.getTexture(Assets.GOOSE_RUN), RUN_FRAME_TIME, SOURCE_SIZE);
        corruptedWalkAnimations = Utilities.createAnimations(assets.getTexture(Assets.CORRUPTED_GOOSE_WALK), WALK_FRAME_TIME, SOURCE_SIZE);
        corruptedRunAnimations = Utilities.createAnimations(assets.getTexture(Assets.CORRUPTED_GOOSE_RUN), RUN_FRAME_TIME, SOURCE_SIZE);
        enragedWalkAnimations = Utilities.createAnimations(assets.getTexture(Assets.ENRAGED_GOOSE_WALK), WALK_FRAME_TIME, SOURCE_SIZE);
        enragedRunAnimations = Utilities.createAnimations(assets.getTexture(Assets.ENRAGED_GOOSE_RUN), RUN_FRAME_TIME, SOURCE_SIZE);
        friendlyWalkAnimations = Utilities.createAnimations(assets.getTexture(Assets.GOOSE_FRIENDLY_WALK), WALK_FRAME_TIME, SOURCE_SIZE);
        friendlyRunAnimations = Utilities.createAnimations(assets.getTexture(Assets.GOOSE_FRIENDLY_RUN), RUN_FRAME_TIME, SOURCE_SIZE);
        this.collision = collision;

        this.player = player;
        this.position.set(position);
    }

    @Override
    public void update(float deltaTime) {
        haloTime += deltaTime;

        if (trappedTimer > 0f) {
            trappedTimer -= deltaTime;
            // A goose that has been trapped between other geese isn't updating, so don t let the pushes pile up
            gooseAI.clearSeparation();
            return;
        }

        gooseAI.update(deltaTime);

        if (gooseAI.isMoving()) {
            stateTime += deltaTime;
        } else {
            stateTime = 0f;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        Vector2 facing = gooseAI.getFacingDirection();
        boolean flip = false;
        int row;

        if (Math.abs(facing.x) > Math.abs(facing.y)) {
            row = ROW_SIDE;
            flip = facing.x < 0f;
        } else if (facing.y > 0f) {
            row = ROW_BACK;
        } else {
            row = ROW_FRONT;
        }

        boolean running = gooseAI.isRunning();
        Animation<TextureRegion>[] animations = running ? runAnimations : walkAnimations;
        if (purified) {
            animations = running ? friendlyRunAnimations : friendlyWalkAnimations;
        } else if (enraged) {
            animations = running ? enragedRunAnimations : enragedWalkAnimations;
        } else if (corrupted) {
            animations = running ? corruptedRunAnimations : corruptedWalkAnimations;
        }
        TextureRegion frame = animations[row].getKeyFrame(stateTime);

        if (flip) {
            batch.draw(frame, position.x + DRAW_SIZE, position.y, -DRAW_SIZE, DRAW_SIZE);
        } else {
            batch.draw(frame, position.x, position.y, DRAW_SIZE, DRAW_SIZE);
        }

        if (purified) {
            renderHalo(batch, animations[row].getKeyFrameIndex(stateTime), row, flip);
        } else if (gooseAI.isAlerted()) {
            renderIcon(batch, alertIcon, gooseAI.getAlertElapsed(), gooseAI.getAlertRemaining());

        } else if (gooseAI.isConfused()){
            renderIcon(batch, confusedIcon, gooseAI.getConfusedElapsed(), gooseAI.getConfusedRemaining());
        }
    }

    // The "?" and "!" fade in and out above the goose's head
    private void renderIcon(SpriteBatch batch, TextureRegion icon, float elapsed, float remaining){
        if (icon == null){
            return;
        }

        float pop = Math.min(1f, elapsed / ICON_POP_SECONDS);
        float alpha = Math.min(1f, remaining / ICON_FADE_SECONDS);
        float w = icon.getRegionWidth() * pop * ICON_SCALE;
        float h = icon.getRegionHeight() * pop * ICON_SCALE;
        float bob = (float) Math.sin(elapsed * 6f) * ICON_BOB;
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(icon, position.x + DRAW_SIZE / 2f - w / 2f, position.y + DRAW_SIZE + ICON_GAP + bob, w, h);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    // keeps the halo on its head
    private void renderHalo(SpriteBatch batch, int column, int row, boolean flip) {
        if (halo == null) return;

        boolean running = gooseAI.isRunning();
        int headTop = running ? RUN_HEAD_TOP[row][column] : WALK_HEAD_TOP[row][column];
        float headXSrc = running ? RUN_HEAD_X[row] : WALK_HEAD_X[row];
        float headX = flip ? (SOURCE_SIZE - headXSrc) : headXSrc;

        float scale = DRAW_SIZE / SOURCE_SIZE;
        float haloW = HALO_WIDTH * scale;
        float haloH = HALO_HEIGHT * scale;
        float bob = 1.2f * MathUtils.sin(haloTime * 4f);
        float x = position.x + headX * scale - haloW / 2f;
        float y = position.y + (SOURCE_SIZE - headTop) * scale + 1f + bob;
        batch.draw(halo.getKeyFrame(haloTime), x, y, haloW, haloH);
    }

    @Override
    //GameWorld calls this for every pair of entities each frame
    public void interact(Entity other) {
        if (other instanceof Goose otherGoose) {
            gooseAI.addSeparationFrom(otherGoose);
        }
    }
    public void setAudio(AudioManager audio){
        this.audio = audio;
    }

    public void onAlerted(){
        if (audio == null) return;
        float cx = position.x + getWidth() / 2f;
        float cy = position.y + getHeight() / 2f;
        audio.playRandomAt(Assets.SFX_GOOSE_HONK, cx, cy, 1f, 0.12f);
    }
    public void distractBy(Bread bread) {
        gooseAI.distractBy(bread);
    }

    public void scareFrom(Vector2 source) {
        displace();
        gooseAI.scareFrom(source);
    }

    // True if standing on honk ring on piece of bread
    public boolean isSettled() {
        return gooseAI.isSettled();
    }

    // True whilst this goose is standing on the honk ring
    public boolean isSwarming(){
        return gooseAI.isSwarming();
    }

    public boolean isChasing(){
        return gooseAI.isChasing();
    }

    public boolean isDistracted(){
        return gooseAI.isDistracted();
    }

    // true if theres no wall in the way between this goose and the player
    public boolean hasLineOfSight() {
        return gooseAI.hasLineOfSight();
    }

    public void renderDebug(ShapeRenderer shapes) {
        gooseAI.renderDebug(shapes);
    }

    public Player getPlayer() {
        return player;
    }

    public CollisionMap getCollision() {  return collision; }

    @Override
    public float getWidth() {
        return DRAW_SIZE;
    }

    @Override
    public float getHeight() {
        return DRAW_SIZE;
    }

    public void trap(float duration) {
        displace();
        if (!isTrapped()) {
            Score.add(50*(GameSession.difficulty_multiplier));
            //New to record when goose dispersed
            Achievements.recordGooseDispersed();
            System.out.println("Goose dispersed" + Achievements.geeseDispersed);
        }
        trappedTimer = Math.max(trappedTimer, duration);
    }

    public boolean isTrapped() {
        return trappedTimer > 0f;
    }
    /*
    This is the lure target and timer so what the goose runs towards the target 
    and stops at a watching distance to stare at the fish until the time expires
    */
   public void lureTo(Vector2 target, float duration) {
        gooseAI.lureTo(target, duration);
    }

    private void displace() {
        if (!corrupted) {
            return;
        }
        corrupted = false;
        if (onDisplaced != null) {
            onDisplaced.run();
        }
    }

    public void setCorrupted(boolean corrupted) {
        this.corrupted = corrupted;
    }

    public boolean isCorrupted() {
        return corrupted;
    }

    public void setOnDisplaced(Runnable onDisplaced) {
        this.onDisplaced = onDisplaced;
    }

    public void setEnraged(boolean enraged) {
        this.enraged = enraged;
    }

    public boolean isEnraged() {
        return enraged;
    }

    public void purify() {
        //NEW to record when a goose is dispersed
        if (!purified) {
            purified = true;
            Achievements.recordGooseDispersed();
        }
    }

    public boolean isPurified() {
        return purified;
    }
}
