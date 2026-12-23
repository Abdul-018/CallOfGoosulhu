import io.github.goldengoose.screen.StartCutsceneScreen;
import io.github.goldengoose.screen.GameScreen;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.Cog;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.world.GameSession;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT1 {

    private static Application application;
    private Cog mockGame;
    private Assets mockAssets;
    private AudioManager mockAudio;
    private Input mockInput;

    @BeforeAll
    static void initGdx() {
        HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
        application = new HeadlessApplication(new com.badlogic.gdx.ApplicationAdapter() {}, config);
        Gdx.gl = mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
    }

    @AfterAll
    static void cleanUp() {
        if (application != null) {
            application.exit();
        }
    }

    @BeforeEach
    void setUp() {
        mockGame = mock(Cog.class);
        mockAssets = mock(Assets.class);
        mockAudio = mock(AudioManager.class);
        mockInput = mock(Input.class);

        mockGame.assets = mockAssets;
        mockGame.audio = mockAudio;
        Gdx.input = mockInput;
    }

    @Test
    void cutsceneEndsAndTransitionsToGameScreenAfterDuration() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(mockGame);

        // before END the game should NOT have switched screens yet
        cutscene.render(5.0f);
        verify(mockGame, never()).changeScreen(any(Screen.class));

        // advance past end
        cutscene.render(8.0f);

        ArgumentCaptor<Screen> screenCaptor = ArgumentCaptor.forClass(Screen.class);
        verify(mockGame, times(1)).changeScreen(screenCaptor.capture());
        assertInstanceOf(GameScreen.class, screenCaptor.getValue(),
                "After the starting cutscene finishes, it should transition to GameScreen.");
    }

    @Test
    void cutsceneSkipWithSpaceTransitionsToGameScreen() {
        StartCutsceneScreen cutscene = new StartCutsceneScreen(mockGame);

        when(mockInput.isKeyJustPressed(Input.Keys.SPACE)).thenReturn(true);
        cutscene.render(0.1f);

        ArgumentCaptor<Screen> screenCaptor = ArgumentCaptor.forClass(Screen.class);
        verify(mockGame, times(1)).changeScreen(screenCaptor.capture());
        assertInstanceOf(GameScreen.class, screenCaptor.getValue(),
                "Pressing SPACE during the cutscene should skip straight to GameScreen.");
    }

    @Test
    void gameSessionSpawnsPlayerInAlternativeCampus() {
        Viewport viewport = new FitViewport(600, 450);

        // uses the exact area & spawn name passed by GameScreen constructor
        GameSession session = new GameSession(
                mockAssets,
                mockAudio,
                viewport,
                "Outside_campus_cthulhu_props",
                "start"
        );

        assertEquals("Outside_campus_cthulhu_props", session.getArea().getName(),
                "Player should spawn in the alternative campus map.");
        assertNotNull(session.getPlayer(),
                "Player instance should be created on game start.");
        assertSame(session.getPlayer(), session.getWorld().getPlayer(),
                "The spawned player should be registered in the alternative campus GameWorld.");
    }
}