import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.goose.Bread;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.items.FriedFish;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Achievements;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.GameWorld;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UT4 {

    private static Application application;

    private MockedStatic<Achievements> stubAchievements;
    private Texture stubSheet;
    private Assets stubAssets;
    private GameSession stubSession;
    private Player player;
    private Inventory inventory;
    private GameWorld world;

    @BeforeAll
    static void initGdx() {
        application = new HeadlessApplication(new ApplicationAdapter() {});
        Gdx.gl = mock(GL20.class, withSettings().stubOnly());
        Gdx.gl20 = Gdx.gl;
    }

    @BeforeEach
    void setUp() {
        // using items would overwrite achievements.json
        stubAchievements = mockStatic(Achievements.class);
        Gdx.input = mock(Input.class);

        stubSheet = mock(Texture.class);
        when(stubSheet.getWidth()).thenReturn(144);
        when(stubSheet.getHeight()).thenReturn(72);
        stubAssets = mock(Assets.class);
        when(stubAssets.getTexture(anyString())).thenReturn(stubSheet);

        player = new Player(null, null);
        inventory = new Inventory();
        Inventory.selectSlot(0);

        stubSession = mock(GameSession.class);
        when(stubSession.getPlayer()).thenReturn(player);
        TiledMap emptyMap = new TiledMap();
        MapLayer spawns = new MapLayer();
        spawns.setName("Spawns");
        emptyMap.getLayers().add(spawns);
        world = new GameWorld(stubSession, emptyMap, null, stubAssets);
        when(stubSession.getWorld()).thenReturn(world);
    }

    @AfterEach
    void tearDown() {
        stubAchievements.close();
    }

    private void addGoose(float distanceFromPlayer) {
        Goose goose = new Goose(player, new Vector2(), null, stubAssets);
        Vector2 centre = player.getCentre(new Vector2());
        goose.setPosition(centre.x + distanceFromPlayer - goose.getWidth() / 2f, centre.y - goose.getHeight() / 2f);
        world.addEntity(goose);
    }

    private void startSwarm() {
        addGoose(90f);
        addGoose(-90f);
        playSeconds(3);
        assertEquals(2, countSwarming());
    }

    private void playSeconds(int seconds) {
        for (int frame = 0; frame < seconds * 60; frame++) {
            world.update(1 / 60f);
        }
    }

    private long countSwarming() {
        return world.getGeese().stream().filter(Goose::isSwarming).count();
    }

    private long countChasing() {
        return world.getGeese().stream().filter(Goose::isChasing).count();
    }

    @Test
    void geeseSwarmPlayerInsideRadius() {
        addGoose(90f);
        addGoose(-90f);
        playSeconds(3);
        assertEquals(2, countSwarming());
    }

    @Test
    void geeseDoNotSwarmPlayerOutsideRadius() {
        addGoose(600f);
        addGoose(-600f);
        playSeconds(3);
        assertEquals(0, countSwarming());
        assertEquals(0, countChasing());
    }

    @Test
    void friedFishStopsSwarmForTenSeconds() {
        startSwarm();
        inventory.pickup(new FriedFish(new Vector2(), stubSheet, stubSheet, inventory, null, stubSession));

        assertTrue(inventory.useCoffeeItem(player));
        playSeconds(1);
        assertEquals(0, countSwarming());
        assertEquals(0, countChasing());

        playSeconds(8);
        assertEquals(0, countSwarming());

        playSeconds(4);
        assertEquals(2, countSwarming());
    }

    @Test
    void breadStopsSwarm() {
        startSwarm();
        world.addEntity(new Bread(player.getCentre(new Vector2()).add(0f, 60f)));

        playSeconds(1);
        assertEquals(0, countSwarming());
        assertEquals(0, countChasing());
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.input = null;
    }
}
