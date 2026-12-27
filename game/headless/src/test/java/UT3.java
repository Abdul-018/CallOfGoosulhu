import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.CollisionMap;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT3 {

    private static Application application;
    private static CollisionMap collision;

    private Input stubInput;
    private Player player;

    @BeforeAll
    static void initGdx() {
        application = new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class, withSettings().stubOnly());
        Gdx.gl20 = Gdx.gl;
        TiledMap map = new TmxMapLoader().load("maps/Outside_campus_cthulhu_props.tmx");
        collision = new CollisionMap(map);
    }

    @BeforeEach
    void setUp() {
        stubInput = mock(Input.class);
        Gdx.input = stubInput;
        player = new Player(null, null);
        player.setCollision(collision);
    }

    private void holdKeyForFiveSeconds(int key) {
        when(stubInput.isKeyPressed(key)).thenReturn(true);
        for (int frame = 0; frame < 300; frame++) {
            player.update(1 / 60f);
        }
    }

    @Test
    void leftEdgeOfMapBlocksPlayer() {
        player.setPosition(464f, 1204f);
        holdKeyForFiveSeconds(Input.Keys.A);
        assertEquals(312f, player.getPosition().x, 3f);
    }

    @Test
    void rightEdgeOfMapBlocksPlayer() {
        player.setPosition(2384f, 1164f);
        holdKeyForFiveSeconds(Input.Keys.D);
        assertEquals(2536f, player.getPosition().x, 3f);
    }

    @Test
    void topEdgeOfMapBlocksPlayer() {
        player.setPosition(1680f, 2400f);
        holdKeyForFiveSeconds(Input.Keys.W);
        assertEquals(2552f, player.getPosition().y, 3f);
    }

    @Test
    void bottomEdgeOfMapBlocksPlayer() {
        player.setPosition(1768f, 472f);
        holdKeyForFiveSeconds(Input.Keys.S);
        assertEquals(320f, player.getPosition().y, 3f);
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.input = null;
    }
}
