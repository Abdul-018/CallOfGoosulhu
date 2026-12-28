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

public class FT8 {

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

    private void walkRightForOneSecond() {
        when(stubInput.isKeyPressed(Input.Keys.D)).thenReturn(true);
        player.update(1f);
    }

    @Test
    void playerMovesAtNormalSpeedOutOfMud() {
        walkRightForOneSecond();
        assertEquals(120f, player.getPosition().x, 0.001f);
    }

    @Test
    void playerSlowsDownInMud() {
        player.setInMud(true);
        walkRightForOneSecond();
        assertEquals(90f, player.getPosition().x, 0.001f);
    }

    @Test
    void playerDoesNotSlowInMudWithSoulBoots() {
        player.equipSoulBoots();
        player.setInMud(true);
        walkRightForOneSecond();
        assertEquals(192f, player.getPosition().x, 0.001f);
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.input = null;
    }
}
