import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.hidden_events.InventoryLock;
import io.github.goldengoose.items.CoffeeMug;
import io.github.goldengoose.items.Item;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Score;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class InventoryLockTest {

    private static Application application;

    private Input stubInput;
    private Player player;
    private Inventory inventory;
    private InventoryLock lock;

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
        Score.reset();
        Inventory.selectSlot(0);
        player = new Player(null, null);
        inventory = new Inventory();
        lock = new InventoryLock(inventory, List.of(new Rectangle(500f, 500f, 64f, 64f)));
    }

    private void touchPit() {
        player.setPosition(500f, 500f);
        lock.interact(player);
    }

    private void leavePit() {
        player.setPosition(0f, 0f);
        lock.interact(player);
    }

    private void waitSeconds(float seconds) {
        lock.update(seconds);
        inventory.update(seconds);
    }

    @Test
    void touchingPitLocksInventory() {
        touchPit();
        assertTrue(inventory.isLocked());
        assertEquals(10f, inventory.getLockTimeLeft(), 0.001f);
    }

    @Test
    void inventoryStaysOpenAwayFromPit() {
        leavePit();
        assertFalse(inventory.isLocked());
    }

    @Test
    void cannotPickUpWhileLocked() {
        touchPit();
        assertFalse(inventory.pickup(mock(Item.class)));
        assertNull(inventory.getItemAt(0));
    }

    @Test
    void cannotUseItemWhileLocked() {
        Item item = mock(Item.class);
        inventory.pickup(item);

        touchPit();

        assertFalse(inventory.useCoffeeItem(player));
        verify(item, never()).use(player);
        assertSame(item, inventory.getItemAt(0));
    }

    @Test
    void buyingWhileLockedCostsNothing() {
        Texture sheet = mock(Texture.class);
        when(sheet.getWidth()).thenReturn(16);
        when(sheet.getHeight()).thenReturn(16);
        CoffeeMug coffee = new CoffeeMug(new Vector2(500f, 500f), sheet, sheet, inventory, null);
        when(stubInput.isKeyJustPressed(Input.Keys.E)).thenReturn(true);

        touchPit();
        Score.reset();
        Score.add(100);

        coffee.interact(player);
        assertEquals(100, Score.get());
        assertNull(inventory.getItemAt(0));

        waitSeconds(10f);
        coffee.interact(player);
        assertEquals(100 - CoffeeMug.PRICE, Score.get());
        assertSame(coffee, inventory.getItemAt(0));
    }

    @Test
    void inventoryUnlocksAfterTenSeconds() {
        touchPit();

        waitSeconds(9f);
        assertTrue(inventory.isLocked());

        waitSeconds(1f);
        assertFalse(inventory.isLocked());
        assertTrue(inventory.pickup(mock(Item.class)));
    }

    @Test
    void pitCanLockAgainAfterTwentySeconds() {
        touchPit();
        leavePit();
        waitSeconds(1f);
        waitSeconds(14f);

        touchPit();
        assertFalse(inventory.isLocked());

        leavePit();
        waitSeconds(1f);
        waitSeconds(4f);

        touchPit();
        assertTrue(inventory.isLocked());
    }

    @AfterAll
    static void cleanUp() {
        application.exit();
        Gdx.gl = null;
        Gdx.gl20 = null;
        Gdx.input = null;
    }
}
