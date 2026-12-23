import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.screen.GameScreen;
import io.github.goldengoose.screen.StartCutsceneScreen;
import io.github.goldengoose.world.GameSession;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.IntBuffer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT1 {

    private static Application application;
    private static GL20 stubGl;
    private static Graphics stubGraphics;

    private Cog mockGame;
    private Assets stubAssets;
    private AudioManager stubAudio;
    private Input stubInput;

    @BeforeAll
    static void initGdx() {
        HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
        application = new HeadlessApplication(new ApplicationAdapter() {}, config);

        // stubOnly() prevents Mockito from recording thousands of GL calls in heap memory
        stubGl = mock(GL20.class, withSettings().stubOnly());

        doAnswer(invocation -> {
            IntBuffer params = invocation.getArgument(2);
            params.put(0, GL20.GL_TRUE);
            return null;
        }).when(stubGl).glGetShaderiv(anyInt(), anyInt(), any(IntBuffer.class));

        doAnswer(invocation -> {
            int pname = invocation.getArgument(1);
            IntBuffer params = invocation.getArgument(2);
            params.put(0, pname == GL20.GL_LINK_STATUS ? GL20.GL_TRUE : 0);
            return null;
        }).when(stubGl).glGetProgramiv(anyInt(), anyInt(), any(IntBuffer.class));

        when(stubGl.glCreateShader(anyInt())).thenReturn(1);
        when(stubGl.glCreateProgram()).thenReturn(1);
        when(stubGl.glGetShaderInfoLog(anyInt())).thenReturn("");
        when(stubGl.glGetProgramInfoLog(anyInt())).thenReturn("");
        when(stubGl.glGenBuffer()).thenReturn(1);
        when(stubGl.glGenTexture()).thenReturn(1);
        when(stubGl.glGenFramebuffer()).thenReturn(1);
        when(stubGl.glCheckFramebufferStatus(anyInt())).thenReturn(GL20.GL_FRAMEBUFFER_COMPLETE);

        Gdx.gl = stubGl;
        Gdx.gl20 = stubGl;

        stubGraphics = mock(Graphics.class, withSettings().stubOnly());
        Graphics.DisplayMode fakeMode = new Graphics.DisplayMode(1920, 1080, 60, 32) {};
        when(stubGraphics.getDisplayMode()).thenReturn(fakeMode);
        when(stubGraphics.getWidth()).thenReturn(1920);
        when(stubGraphics.getHeight()).thenReturn(1080);
        Gdx.graphics = stubGraphics;
    }

    @AfterAll
    static void cleanUp() {
        if (application != null) {
            application.exit();
            application = null;
        }
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.graphics = null;
        Gdx.input = null;
    }

    @BeforeEach
    void setUp() {
        // Only mockGame needs invocation tracking for verify(mockGame).changeScreen(...)
        mockGame = mock(Cog.class);
        mockGame.batch = mock(SpriteBatch.class, withSettings().stubOnly());

        stubAssets = mock(Assets.class, withSettings().stubOnly());
        stubAudio = mock(AudioManager.class, withSettings().stubOnly());
        stubInput = mock(Input.class, withSettings().stubOnly());

        mockGame.assets = stubAssets;
        mockGame.audio = stubAudio;
        Gdx.input = stubInput;

        Texture stubTexture = mock(Texture.class, withSettings().stubOnly());
        when(stubTexture.getWidth()).thenReturn(512);
        when(stubTexture.getHeight()).thenReturn(512);
        when(stubAssets.getTexture(anyString())).thenReturn(stubTexture);

        TextureAtlas stubAtlas = mock(TextureAtlas.class, withSettings().stubOnly());
        when(stubAtlas.findRegions(anyString())).thenReturn(new Array<>());
        when(stubAssets.getAtlas(anyString())).thenReturn(stubAtlas);
    }

    @AfterEach
    void tearDown() {
        Gdx.input = null;
    }

    @Test
    void cutsceneEndsAndTransitionsToGameScreenAfterDuration() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(mockGame);
        GameScreen createdGameScreen = null;
        try {
            cutscene.render(5.0f);
            verify(mockGame, never()).changeScreen(any(Screen.class));

            cutscene.render(8.0f);

            ArgumentCaptor<Screen> screenCaptor = ArgumentCaptor.forClass(Screen.class);
            verify(mockGame, times(1)).changeScreen(screenCaptor.capture());
            assertInstanceOf(GameScreen.class, screenCaptor.getValue(),
                    "After the starting cutscene finishes, it should transition to GameScreen.");
            createdGameScreen = (GameScreen) screenCaptor.getValue();
        } finally {
            cutscene.dispose();
            if (createdGameScreen != null) {
                createdGameScreen.dispose();
            }
        }
    }

    @Test
    void cutsceneSkipWithSpaceTransitionsToGameScreen() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(mockGame);
        GameScreen createdGameScreen = null;
        try {
            when(stubInput.isKeyJustPressed(Input.Keys.SPACE)).thenReturn(true);
            cutscene.render(0.1f);

            ArgumentCaptor<Screen> screenCaptor = ArgumentCaptor.forClass(Screen.class);
            verify(mockGame, times(1)).changeScreen(screenCaptor.capture());
            assertInstanceOf(GameScreen.class, screenCaptor.getValue(),
                    "Pressing SPACE during the cutscene should skip straight to GameScreen.");
            createdGameScreen = (GameScreen) screenCaptor.getValue();
        } finally {
            cutscene.dispose();
            if (createdGameScreen != null) {
                createdGameScreen.dispose();
            }
        }
    }

    @Test
    void gameSessionSpawnsPlayerInAlternativeCampus() {
        Viewport viewport = new FitViewport(600, 450);

        GameSession session = new GameSession(
                stubAssets,
                stubAudio,
                viewport,
                "Outside_campus_cthulhu_props",
                "start"
        );
        try {
            assertEquals("Outside_campus_cthulhu_props", session.getArea().getName(),
                    "Player should spawn in the alternative campus map.");
            assertNotNull(session.getPlayer(),
                    "Player instance should be created on game start.");
            assertSame(session.getPlayer(), session.getWorld().getPlayer(),
                    "The spawned player should be registered in the alternative campus GameWorld.");
        } finally {
            session.dispose();
        }
    }
}