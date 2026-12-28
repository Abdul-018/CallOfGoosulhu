import java.nio.IntBuffer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.world.GameSession;

public class FT10 {

    private static Application app;
    private static GL20 gl;
    private static Graphics graphics;

    private Cog game;
    private Assets assets;
    private AudioManager audio;
    private Input input;

    @BeforeAll
    static void init() {
        app = new HeadlessApplication(new ApplicationAdapter() {}, new HeadlessApplicationConfiguration());

        gl = mock(GL20.class, withSettings().stubOnly());
        doAnswer(i -> {
            ((IntBuffer) i.getArgument(2)).put(0, GL20.GL_TRUE);
            return null;
        }).when(gl).glGetShaderiv(anyInt(), anyInt(), any(IntBuffer.class));
        doAnswer(i -> {
            ((IntBuffer) i.getArgument(2)).put(0, (int) i.getArgument(1) == GL20.GL_LINK_STATUS ? GL20.GL_TRUE : 0);
            return null;
        }).when(gl).glGetProgramiv(anyInt(), anyInt(), any(IntBuffer.class));
        when(gl.glCreateShader(anyInt())).thenReturn(1);
        when(gl.glCreateProgram()).thenReturn(1);
        when(gl.glGetShaderInfoLog(anyInt())).thenReturn("");
        when(gl.glGetProgramInfoLog(anyInt())).thenReturn("");
        when(gl.glGenBuffer()).thenReturn(1);
        when(gl.glGenTexture()).thenReturn(1);
        when(gl.glGenFramebuffer()).thenReturn(1);
        when(gl.glCheckFramebufferStatus(anyInt())).thenReturn(GL20.GL_FRAMEBUFFER_COMPLETE);
        Gdx.gl = Gdx.gl20 = gl;

        graphics = mock(Graphics.class, withSettings().stubOnly());
        when(graphics.getDisplayMode()).thenReturn(new Graphics.DisplayMode(1920, 1080, 60, 32) {});
        when(graphics.getWidth()).thenReturn(1920);
        when(graphics.getHeight()).thenReturn(1080);
        Gdx.graphics = graphics;
    }

    @AfterAll
    static void cleanup() {
        if (app != null) app.exit();
        Gdx.gl = Gdx.gl20 = null;
        Gdx.graphics = null;
        Gdx.input = null;
    }

    @BeforeEach
    void setup() {
        game = mock(Cog.class);
        game.batch = mock(SpriteBatch.class, withSettings().stubOnly());
        assets = mock(Assets.class, withSettings().stubOnly());
        audio = mock(AudioManager.class, withSettings().stubOnly());
        input = mock(Input.class, withSettings().stubOnly());
        game.assets = assets;
        game.audio = audio;
        Gdx.input = input;

        Texture tex = mock(Texture.class, withSettings().stubOnly());
        when(tex.getWidth()).thenReturn(512);
        when(tex.getHeight()).thenReturn(512);
        when(assets.getTexture(anyString())).thenReturn(tex);

        TextureAtlas atlas = mock(TextureAtlas.class, withSettings().stubOnly());
        when(atlas.findRegions(anyString())).thenReturn(new Array<>());
        when(assets.getAtlas(anyString())).thenReturn(atlas);
    }

    @AfterEach
    void teardown() {
        Gdx.input = null;
    }


    @Test
    void testVendingSpawnsThenWorks() {
        when(input.isKeyJustPressed(Input.Keys.E)).thenReturn(true);
        boolean output = true;
        GameSession session = new GameSession(assets, audio, new FitViewport(600, 450),
                "Outside_campus_cthulhu_props", "start");
        //update to move pending entities into entities
        session.update(0.1f);

        if (false == session.getArea().getBreadDispenser().isHidden()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.getPlayer().grantSafeTime(100);
        session.getPlayer().setPosition(1509, 1720);
        session.update(0.05f);
        if (false == session.getArea().getBreadDispenser().isPoppingUp()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.update(0.5f);
        if (false == session.getArea().getBreadDispenser().isReady()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.update(0.5f);
        if (false == session.getArea().getBreadDispenser().isDispensed()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        try {
            assertEquals(true, output);
        } finally {
            session.dispose();
        }
    }

    @Test
    void testGeeseDistractedbyBread() {
        when(input.isKeyJustPressed(Input.Keys.E)).thenReturn(true);
        boolean output = true;
        GameSession session = new GameSession(assets, audio, new FitViewport(600, 450),
                "Outside_campus_cthulhu_props", "start");
        //update to move pending entities into entities
        session.update(0.1f);
        Goose trialGooseAddress = new Goose(session.getPlayer(), new Vector2(1509, 1720), session.getArea().getCollision(), assets);
        session.getWorld().addEntity(trialGooseAddress);
        if (false == session.getArea().getBreadDispenser().isHidden()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.getPlayer().grantSafeTime(100);
        session.getPlayer().setPosition(1509, 1720);
        session.update(0.05f);
        if (false == session.getArea().getBreadDispenser().isPoppingUp()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.update(0.5f);
        if (false == session.getArea().getBreadDispenser().isReady()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        
        if (true == trialGooseAddress.isDistracted()){
            assertEquals(false, true);
            session.dispose();
            return;
        }
        session.update(0.5f);
        if (false == session.getArea().getBreadDispenser().isDispensed()){
            assertEquals(true, false);
            session.dispose();
            return;
        }
        session.update(0.5f);
        session.update(0.5f);
        session.update(0.5f);
        output = trialGooseAddress.isDistracted();
        try {
            assertEquals(true, output);
        } finally {
            session.dispose();
        }
    }
}