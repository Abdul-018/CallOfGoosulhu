import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.headless.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Array;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.screen.GameScreen;
import io.github.goldengoose.util.InputManager;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.nio.IntBuffer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FT4 {

    private static Application app;
    private static GL20 gl;
    private static Graphics graphics;

    private Cog game;
    private Assets assets;
    private AudioManager audio;
    private Input input;
    private GameScreen screen;
    private MockedStatic<InputManager> inputMock;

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
        when(game.batch.getTransformMatrix()).thenReturn(new Matrix4());
        when(game.batch.getProjectionMatrix()).thenReturn(new Matrix4());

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

        inputMock = mockStatic(InputManager.class);
        inputMock.when(InputManager::pause).thenReturn(false);
        inputMock.when(InputManager::tome).thenReturn(false);
        inputMock.when(InputManager::escape).thenReturn(false);
        inputMock.when(InputManager::help).thenReturn(false);

        screen = new GameScreen(game);
        screen.resize(1920, 1080);
        setPaused(false);
    }

    @AfterEach
    void teardown() {
        if (inputMock != null) inputMock.close();
        if (screen != null) screen.dispose();
        Gdx.input = null;
    }

    private boolean isPaused() {
        try {
            Field f = GameScreen.class.getDeclaredField("paused");
            f.setAccessible(true);
            return f.getBoolean(screen);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private void setPaused(boolean val) {
        try {
            Field f = GameScreen.class.getDeclaredField("paused");
            f.setAccessible(true);
            f.setBoolean(screen, val);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testPause() {
        when(input.isKeyPressed(Input.Keys.W)).thenReturn(true);
        screen.render(5f);
        assertFalse(isPaused());

        inputMock.when(InputManager::pause).thenReturn(true);
        screen.render(0.016f);
        assertTrue(isPaused());
    }

    @Test
    void togglePause() {
        inputMock.when(InputManager::pause).thenReturn(true);

        screen.render(0.016f);
        assertTrue(isPaused());

        screen.render(0.016f);
        assertFalse(isPaused());

        screen.render(0.016f);
        assertTrue(isPaused());
    }
}