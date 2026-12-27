import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.headless.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.screen.*;
import io.github.goldengoose.world.GameSession;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;

import java.nio.IntBuffer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT1 {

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
    void testCutsceneEnd() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(game);
        GameScreen next = null;
        try {
            cutscene.render(5f);
            verify(game, never()).changeScreen(any());

            cutscene.render(8f);
            ArgumentCaptor<Screen> captor = ArgumentCaptor.forClass(Screen.class);
            verify(game).changeScreen(captor.capture());
            assertInstanceOf(GameScreen.class, captor.getValue());
            next = (GameScreen) captor.getValue();
        } finally {
            cutscene.dispose();
            if (next != null) next.dispose();
        }
    }

    @Test
    void testCutsceneSkip() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(game);
        GameScreen next = null;
        try {
            when(input.isKeyJustPressed(Input.Keys.SPACE)).thenReturn(true);
            cutscene.render(0.1f);

            ArgumentCaptor<Screen> captor = ArgumentCaptor.forClass(Screen.class);
            verify(game).changeScreen(captor.capture());
            assertInstanceOf(GameScreen.class, captor.getValue());
            next = (GameScreen) captor.getValue();
        } finally {
            cutscene.dispose();
            if (next != null) next.dispose();
        }
    }

    @Test
    void testPlayerSpawn() {
        GameSession session = new GameSession(assets, audio, new FitViewport(600, 450),
                "Outside_campus_cthulhu_props", "start");
        try {
            assertEquals("Outside_campus_cthulhu_props", session.getArea().getName());
            assertNotNull(session.getPlayer());
            assertSame(session.getPlayer(), session.getWorld().getPlayer());
        } finally {
            session.dispose();
        }
    }
}