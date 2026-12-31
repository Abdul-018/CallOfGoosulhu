package io.github.goldengoose.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.GameTimer;

import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.ui.AchievementPopup;
import io.github.goldengoose.ui.HelpOverlay;
import io.github.goldengoose.ui.GuideArrow;
import io.github.goldengoose.ui.Hud;
import io.github.goldengoose.ui.PauseMenu;
import io.github.goldengoose.ui.TentacleFade;
import io.github.goldengoose.ui.TomeMenu;
import io.github.goldengoose.util.InputManager;
import io.github.goldengoose.util.Utilities;
import io.github.goldengoose.world.Achievements;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.ObjectiveSystem;
import io.github.goldengoose.world.Score;
import io.github.goldengoose.ui.MapOverlay;

/**
- UR_WIN: "The player must get to the escape portal by dispersing the obstructing geese, before the timer ends, to win." (See portal)
- FR_TIMER_COUNTDOWN: "The system shall end the game once timer is up"
 *
- The main gameplay screen. Updates and draws the current map, HUD, pause menu and spell tome, and
- runs the ending: time up or patience gone or portal end, then the zoom, tentacles and end cutscene.
 */
public class GameScreen implements Screen {
    private static final float ENDING_LENGTH = 3f;
    private static final float ENDING_ZOOM = 0.25f;
    private static final float PULL_LENGTH = 1.5f;

    private final Cog game;
    private final Viewport worldViewport = new FitViewport(600, 450);
    private final Viewport hudViewport = new ScreenViewport();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final InputMultiplexer multiplexer = new InputMultiplexer();

    private final Vector2 mouseWorldPosition = new Vector2();
    private static Vector2 mouseWorldPositionStatic = new Vector2();
    private final Vector2 playerPos = new Vector2();
    private final Vector2 pullStart = new Vector2();
    private final Vector2 pullEnd = new Vector2();
    private final Rectangle playerFeet = new Rectangle();

    private final PauseMenu pauseMenu;
    private final HelpOverlay helpOverlay;
    private final GuideArrow guideArrow;
    private final TomeMenu tomeMenu;
    private final BitmapFont hudFont = Utilities.createFont(CogFonts.UNCIALANTIQUA, 24);
    private final BitmapFont objectiveFont = Utilities.smooth(Utilities.createFont(CogFonts.UNCIALANTIQUA, 40, 2f, Color.BLACK, Color.WHITE));
    private final Hud hud;
    private final Rectangle viewRect = new Rectangle();
    private final GameSession session;
    private final TentacleFade tentacleFade;
    private final Texture whitePixel;

    private float opacity = 0.75f;

    private final Texture easyDifficultyTexture;
    private final Texture mediumDifficultyTexture;
    private final Texture hardDifficultyTexture;


    private final Inventory inventory;
    private final MapOverlay map;

    private boolean paused = true;
    private boolean helping = false;
    private boolean tomeOpen = false;
    private boolean mapOpen = false;
    private boolean debug = false;
    private boolean gameOver = false;
    private float surviveTime = 0f;
    private float gameOverTimer = -1f;
    private boolean gameOverWon = false;
    private float endingTime = -1f;
    private float pullTime = -1f;

    public GameScreen(final Cog game) {
        this.game = game;
        session = new GameSession(game.assets, game.audio, worldViewport, "Outside_campus_cthulhu_props", "start");
        pauseMenu = new PauseMenu(game);
        helpOverlay = new HelpOverlay(game, worldViewport);
        guideArrow = new GuideArrow(game.assets);

        tomeMenu = new TomeMenu(game, game.assets.getTexture(Assets.SPELL_TOME_EMPTY), session.getSpellTome());
        hud = new Hud(game.assets, 5 * 60);
        tentacleFade = new TentacleFade(game.assets);

        inventory = new Inventory();
        Score.reset();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
        multiplexer.addProcessor(pauseMenu.getStage());
        multiplexer.addProcessor(helpOverlay.getStage());
        multiplexer.addProcessor(session.getSpellTome().getInputProcessor());
        multiplexer.addProcessor(gameInput);

        easyDifficultyTexture = game.assets.getTexture(Assets.EASY_DIFFICULTY_ICON);
        mediumDifficultyTexture = game.assets.getTexture(Assets.MEDIUM_DIFFICULTY_ICON);
        hardDifficultyTexture = game.assets.getTexture(Assets.HARD_DIFFICULTY_ICON);

        map = new MapOverlay(game, hudViewport);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        InputManager.locked = session.getPlayer().isTransformed();
        if (InputManager.locked) Gdx.input.setInputProcessor(null);

        if (!tomeOpen && InputManager.pause()) {
            opacity = 0.75f;
            paused = !paused;
            pauseMenu.setVisible(paused);
            pauseMenu.closeTutorial();
        }
        if ((paused == tomeOpen) && InputManager.tome()) {
            tomeOpen = !tomeOpen;
            opacity = 0.75f;
            paused = tomeOpen;
            session.getSpellTome().setVisible(!tomeOpen);
        }

        if (tomeOpen && InputManager.escape()) {
            tomeOpen = false;
            paused = tomeOpen;
        }


        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            debug = !debug;
            session.setDebug(debug);
        }

        if (InputManager.help()) {
            // Open help menu
            helping = !helping;
            opacity = 0.35f;
            paused = helping;
            helpOverlay.setVisible(helping);
        }
        if (helping && InputManager.escape()) {
            helping = false;
            helpOverlay.setVisible(false);
        }

        if (InputManager.map()){
            mapOpen = !mapOpen;
            opacity = 0.9f;
            paused = mapOpen;
        }

        if (mapOpen && InputManager.escape()){
            mapOpen = false;
        }


        if (!paused) {
            session.update(delta);
            Score.update(delta);
            hud.update(delta, session.getTimer().getSecondsRemaining());
            hud.updatePatience(session.getPatienceSystem().getPatience());

            if (!gameOver) {
                surviveTime += delta;
                while (surviveTime >= 1f) {
                    surviveTime -= 1f;
                    Score.add(2 * (GameSession.difficulty_multiplier));
                }
            }

            if (checkTimer(session.getTimer())) {
                session.getPlayer().transformIntoGoose(game.assets.getTexture(Assets.GOOSE_WALK));
                gameOverTimer = 2f;
                gameOverWon = false;
                //NEW to record score after game
                Achievements.recordScore(Score.get());
            }
            if (session.getPatienceSystem().isTransformed() && !gameOver) {
                gameOver = true;
                session.getPlayer().transformIntoGoose(game.assets.getTexture(Assets.GOOSE_WALK));
                gameOverTimer = 2f;
                gameOverWon = false;
                //NEW to record score after game
                Achievements.recordScore(Score.get());
            }
            Player player = session.getPlayer();
            Rectangle portal = session.getArea().getPortal();
            if (portal != null && !gameOver && portal.overlaps(player.getHitbox(playerFeet))) {
                gameOver = true;
                gameOverWon = true;
                //NEW to reecord score after game won
                Achievements.recordGameWon(Score.get());
                pullTime = 0f;
                pullStart.set(player.getPosition());
                portal.getCenter(pullEnd);
                pullEnd.sub(player.getWidth() / 2f, player.getHeight() / 2f);
            }
            if (pullTime >= 0f) {
                pullTime += delta;
                float pulling = Math.min(pullTime / PULL_LENGTH, 1f);
                player.getPosition().set(pullStart).lerp(pullEnd, pulling);
                player.setPulling(pulling);
                if (pulling >= 1f && endingTime < 0f) {
                    endingTime = 0f;
                }
            }
            if (gameOverTimer > 0) {
                gameOverTimer -= delta;
                if (gameOverTimer <= 0) {
                    endingTime = 0f;
                }
            }
            if (endingTime >= 0f) {
                endingTime += delta;
                if (endingTime >= ENDING_LENGTH) {
                    game.changeScreen(new EndCutsceneScreen(game, gameOverWon));
                }
            }
        }

        float ending = 0f;
        if (endingTime >= 0f) {
            ending = Math.min(endingTime / ENDING_LENGTH, 1f);
        }

        session.getPlayer().getCentre(playerPos);
        OrthographicCamera camera = (OrthographicCamera) worldViewport.getCamera();
        camera.position.set(playerPos.x, playerPos.y, 0f);
        camera.zoom = MathUtils.lerp(1f, ENDING_ZOOM, ending);
        worldViewport.apply();

        viewRect.set(camera.position.x - camera.viewportWidth / 2, camera.position.y - camera.viewportHeight / 2,
            camera.viewportWidth, camera.viewportHeight);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        session.getArea().render(game.batch, camera, viewRect);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        session.draw(game.batch);
        guideArrow.draw(game.batch, session, delta);
        game.batch.end();

        if (debug) renderDebug();

        hudViewport.apply();
        drawTeleportFlash();
        hud.draw(game.batch, hudViewport, hudFont, session.getSpellTome(), session.getKeyState(), session.getInventory(), session.getPlayer(), session.getEventManager());
        shapes.setProjectionMatrix(hudViewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        session.getSpellTome().drawShapes(shapes, hudViewport);
        shapes.end();

        game.batch.setProjectionMatrix(hudViewport.getCamera().combined);
        game.batch.begin();
        session.getSpellTome().drawSprites(game.batch, hudViewport);
        game.batch.end();

        drawObjective();

        if (paused) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapes.setProjectionMatrix(hudViewport.getCamera().combined);
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0f, 0f, 0f, opacity);
            shapes.rect(0, 0, hudViewport.getWorldWidth(), hudViewport.getWorldHeight());
            shapes.end();
            pauseMenu.act(delta);
            pauseMenu.draw();

            if (pauseMenu.isTutorialOpen()) {
                session.getSpellTome().setVisible(false);
            } else {
                session.getSpellTome().setVisible(true);
            }
        }

        if (helping) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            shapes.setProjectionMatrix(hudViewport.getCamera().combined);
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(0f, 0f, 0f, opacity);
            shapes.rect(0, 0, hudViewport.getWorldWidth(), hudViewport.getWorldHeight());
            shapes.end();

            helpOverlay.draw(game.batch, hudViewport, session.getSpellTome());
        }

        if (tomeOpen) {
            game.batch.setProjectionMatrix(hudViewport.getCamera().combined);
            game.batch.begin();
            tomeMenu.draw(game.batch, hudViewport);
            game.batch.end();
        }

        float tentacles = Math.max(ending * 2f - 1f, 0f);
        hudViewport.apply();
        tentacleFade.draw(game.batch, hudViewport, tentacles);

        AchievementPopup.draw(hudViewport);

        if (mapOpen){
            map.draw(game.batch, session.getArea().getName());
        }

    }

    // white flash when u go through a portal, starts full and fades out as the teleport finishes
    private void drawTeleportFlash() {
        float alpha = session.getPlayer().getTeleportProgress();
        if (alpha <= 0f) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        game.batch.setProjectionMatrix(hudViewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(1f, 1f, 1f, alpha);
        game.batch.draw(whitePixel, 0, 0, hudViewport.getWorldWidth(), hudViewport.getWorldHeight());
        game.batch.setColor(Color.WHITE);
        game.batch.end();
    }

    private void drawObjective() {
        ObjectiveSystem obj = session.getObjectiveSystem();
        if (!obj.isVisible()) return;

        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();
        float textWidth = w * 0.55f;

        objectiveFont.getData().setScale(h / Gdx.graphics.getDisplayMode().height);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        game.batch.setProjectionMatrix(hudViewport.getCamera().combined);
        game.batch.begin();
        objectiveFont.setColor(1f, 1f, 1f, obj.getAlpha());
        objectiveFont.draw(game.batch, obj.getCurrentObjective(),
            (w - textWidth) / 2f, h * 0.93f, textWidth, Align.center, true);
        objectiveFont.setColor(Color.WHITE);
        game.batch.end();
    }

    private final InputAdapter gameInput = new InputAdapter() {
        @Override
        public boolean keyDown(int keycode) {
            if (paused) return false;
            if (Inventory.selectByKey(keycode)) {
                return true;
            }
            if (keycode == Input.Keys.F) {
                return session.getInventory().useCoffeeItem(session.getPlayer());
            }
            return false;
        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (paused) return false;
            if (button == Input.Buttons.LEFT) {
                worldViewport.unproject(mouseWorldPosition.set(screenX, screenY));
                mouseWorldPositionStatic = mouseWorldPosition;
                if (!session.clickDoor(mouseWorldPosition)) {
                    session.getSpellTome().activateSelectedSpell(mouseWorldPosition);
                }
                return true;
            }
            if (button == Input.Buttons.RIGHT) {
                worldViewport.unproject(mouseWorldPosition.set(screenX, screenY));
                mouseWorldPositionStatic = mouseWorldPosition;
                return session.getInventory().useCoffeeItem(session.getPlayer());
            }
            return false;
        }
    };

    private void renderDebug() {
        shapes.setProjectionMatrix(worldViewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        session.getWorld().renderDebug(shapes);
        shapes.end();
    }

    public boolean checkTimer(GameTimer timer){
        if (timer.isTimeUp() && !gameOver){
            gameOver = true;
            gameOverWon = false;
            return true;
        }
        return false;
    }

    @Override
    public void resize(int width, int height) {
        worldViewport.update(width, height);
        hudViewport.update(width, height, true);
        pauseMenu.resize(width, height);
        helpOverlay.resize(width,height);
    }
    public static Vector2 getMouseWorldPositionStatic(){
        return new Vector2(mouseWorldPositionStatic.x,mouseWorldPositionStatic.y);
    }

    public boolean getGameOverWon(){
        return this.gameOverWon;
    }

    @Override
    public void dispose() {
        shapes.dispose();
        pauseMenu.dispose();
        helpOverlay.dispose();
        tomeMenu.dispose();
        hudFont.dispose();
        objectiveFont.dispose();
        hud.dispose();
        tentacleFade.dispose();
        whitePixel.dispose();
        map.dispose();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
