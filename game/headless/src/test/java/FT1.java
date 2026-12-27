import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import io.github.goldengoose.player.Player;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FT1 {

    private static Application application;

    private Input stubInput;
    private Player player;

    @BeforeAll
    static void initGdx() {
        application = new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class, withSettings().stubOnly());
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        stubInput = mock(Input.class);
        Gdx.input = stubInput;
        player = new Player(null, null);
    }

    private void holdKeysForOneSecond(int... keys) {
        for (int key : keys) {
            when(stubInput.isKeyPressed(key)).thenReturn(true);
        }
        player.update(1f);
    }

    private void assertPosition(float x, float y) {
        assertEquals(x, player.getPosition().x, 0.001f);
        assertEquals(y, player.getPosition().y, 0.001f);
    }

    @Test
    void wMovesUp() {
        holdKeysForOneSecond(Input.Keys.W);
        assertPosition(0f, 120f);
    }

    @Test
    void sMovesDown() {
        holdKeysForOneSecond(Input.Keys.S);
        assertPosition(0f, -120f);
    }

    @Test
    void aMovesLeft() {
        holdKeysForOneSecond(Input.Keys.A);
        assertPosition(-120f, 0f);
    }

    @Test
    void dMovesRight() {
        holdKeysForOneSecond(Input.Keys.D);
        assertPosition(120f, 0f);
    }

    @Test
    void wAndAMovesUpLeft() {
        holdKeysForOneSecond(Input.Keys.W, Input.Keys.A);
        assertPosition(-84.853f, 84.853f);
    }

    @Test
    void wAndDMovesUpRight() {
        holdKeysForOneSecond(Input.Keys.W, Input.Keys.D);
        assertPosition(84.853f, 84.853f);
    }

    @Test
    void sAndAMovesDownLeft() {
        holdKeysForOneSecond(Input.Keys.S, Input.Keys.A);
        assertPosition(-84.853f, -84.853f);
    }

    @Test
    void sAndDMovesDownRight() {
        holdKeysForOneSecond(Input.Keys.S, Input.Keys.D);
        assertPosition(84.853f, -84.853f);
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.input = null;
    }
}
