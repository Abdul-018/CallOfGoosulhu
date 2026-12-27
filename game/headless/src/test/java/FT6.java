import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.headless.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.spells.*;
import io.github.goldengoose.world.*;
import org.junit.jupiter.api.*;

import java.nio.IntBuffer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FT6 {

    private static Application app;
    private static GL20 gl;
    private static Graphics graphics;

    private GameSession session;
    private Assets assets;
    private SpellTome tome;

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
    }

    @BeforeEach
    void setup() {
        assets = mock(Assets.class, withSettings().stubOnly());
        AudioManager audio = mock(AudioManager.class, withSettings().stubOnly());
        GameWorld world = mock(GameWorld.class, withSettings().stubOnly());
        Player player = mock(Player.class, withSettings().stubOnly());
        Texture tex = mock(Texture.class, withSettings().stubOnly());

        when(tex.getWidth()).thenReturn(288);
        when(tex.getHeight()).thenReturn(96);
        when(assets.getTexture(anyString())).thenReturn(tex);
        when(player.getPosition()).thenReturn(new Vector2(0f, 0f));

        session = mock(GameSession.class, withSettings().stubOnly());
        when(session.getAssets()).thenReturn(assets);
        when(session.getAudio()).thenReturn(audio);
        when(session.getWorld()).thenReturn(world);
        when(session.getPlayer()).thenReturn(player);

        tome = new SpellTome(tex, session);
    }

    @Test
    void testSpellSelect() {
        Spell s1 = new PentagramTrapSpell(session, assets);
        Spell s2 = new PentagramTrapSpell(session, assets);

        assertTrue(tome.addSpell(s1));
        assertFalse(tome.addSpell(s1)); // duplicate
        assertTrue(tome.addSpell(s2));

        assertSame(s1, tome.getSelectedSpell());
        assertTrue(tome.selectSpell(1));
        assertSame(s2, tome.getSelectedSpell());

        assertFalse(tome.selectSpell(-1));
        assertFalse(tome.selectSpell(5));
    }

    @Test
    void testSpellCastAndCooldown() {
        Spell spell = new PentagramTrapSpell(session, assets);
        tome.addSpell(spell);

        assertFalse(tome.activateSelectedSpell(new Vector2(500f, 500f))); // out of range
        assertTrue(tome.activateSelectedSpell(new Vector2(50f, 0f)));
        assertTrue(spell.getCooldownPercent() > 0f);
        assertFalse(tome.activateSelectedSpell(new Vector2(50f, 0f))); // on cooldown

        tome.update(60f);
        assertEquals(0f, spell.getCooldownPercent(), 0.001f);
        assertTrue(tome.activateSelectedSpell(new Vector2(50f, 0f)));
    }
}