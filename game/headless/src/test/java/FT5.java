import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.player.Player;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FT5 {

    private static final float FRAME = 1 / 60f;

    private static Application application;

    private Assets stubAssets;
    private Player player;

    @BeforeAll
    static void initGdx() {
        application = new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class, withSettings().stubOnly());
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        Texture stubSheet = mock(Texture.class);
        when(stubSheet.getWidth()).thenReturn(144);
        when(stubSheet.getHeight()).thenReturn(72);
        stubAssets = mock(Assets.class);
        when(stubAssets.getTexture(anyString())).thenReturn(stubSheet);
        player = new Player(null, null);
    }

    // geese face right when they spawn, so a goose to the left of the player is looking at them
    private Goose gooseAt(float distanceFromPlayer) {
        Goose goose = new Goose(player, new Vector2(), null, stubAssets);
        Vector2 centre = player.getCentre(new Vector2());
        goose.setPosition(centre.x + distanceFromPlayer - goose.getWidth() / 2f, centre.y - goose.getHeight() / 2f);
        return goose;
    }

    private float distanceToPlayer(Goose goose) {
        return goose.getCentre(new Vector2()).dst(player.getCentre(new Vector2()));
    }

    @Test
    void gooseChasesPlayerItHearsBehindIt() {
        Goose goose = gooseAt(90f);
        goose.update(FRAME);
        assertTrue(goose.isChasing());
    }

    @Test
    void gooseChasesPlayerItSeesInFront() {
        Goose goose = gooseAt(-200f);
        goose.update(FRAME);
        assertTrue(goose.isChasing());
    }

    @Test
    void gooseIgnoresPlayerOutsideRadius() {
        Goose tooFarToHear = gooseAt(160f);
        Goose tooFarToSee = gooseAt(-400f);
        tooFarToHear.update(FRAME);
        tooFarToSee.update(FRAME);
        assertFalse(tooFarToHear.isChasing());
        assertFalse(tooFarToSee.isChasing());
    }

    @Test
    void chasingGooseGetsCloserToPlayer() {
        Goose goose = gooseAt(-200f);
        float startDistance = distanceToPlayer(goose);
        for (int frame = 0; frame < 60; frame++) {
            goose.update(FRAME);
        }
        assertTrue(distanceToPlayer(goose) < startDistance);
    }

    @Test
    void gooseStopsChasingWhenPlayerGetsAway() {
        Goose goose = gooseAt(-200f);
        goose.update(FRAME);
        assertTrue(goose.isChasing());

        player.setPosition(1000f, 0f);
        goose.update(FRAME);
        assertFalse(goose.isChasing());
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
    }
}
