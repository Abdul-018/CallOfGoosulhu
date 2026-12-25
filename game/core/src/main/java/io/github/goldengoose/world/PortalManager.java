package io.github.goldengoose.world;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.spells.Portal;
import io.github.goldengoose.util.InputManager;

// New code
/**
 * keeps tabs on the blue + orange portal for the whole run (they can be in diff areas too). shows the
 * E prompt when ur stood on one thats ready and chucks u over to the other one
 */
public class PortalManager {
    private static final float PROMPT_GAP = -20f;
    private static final float PROMPT_BOB = 2f;
    private static final float PROMPT_BOB_SPEED = 3f;
    private static final float TELEPORT_COOLDOWN = 0.5f;
    // drops u a bit below the middle so it looks like u stepped out of it
    private static final float EXIT_NUDGE = 6f;

    private final GameSession session;
    private final Assets assets;

    private Portal blue;
    private Portal orange;
    private Portal standingOn;
    private float cooldown = 0f;
    private float pulseTime = 0f;

    private final Rectangle feet = new Rectangle();
    private final Rectangle touch = new Rectangle();
    private final Vector2 exit = new Vector2();

    public PortalManager(GameSession session, Assets assets) {
        this.session = session;
        this.assets = assets;
    }

    /** opens a new portal in the current area, the old one of the same colour gets closed */
    public void place(Portal.Colour colour, Vector2 centre) {
        String texture = colour == Portal.Colour.BLUE ? Assets.PORTAL_BLUE : Assets.PORTAL_ORANGE;
        Portal portal = new Portal(colour, centre, assets.getTexture(texture), session.getArea().getName());
        session.getWorld().addEntity(portal);

        Portal old = get(colour);
        if (old != null) old.close();

        if (colour == Portal.Colour.BLUE) blue = portal;
        else orange = portal;
    }

    public void update(float delta) {
        pulseTime += delta;
        if (cooldown > 0f) cooldown -= delta;

        standingOn = findStandingOn();
        if (standingOn != null && InputManager.interact()) {
            teleport(standingOn, partner(standingOn));
        }
    }

    private Portal findStandingOn() {
        if (cooldown > 0f || !isReady()) return null;

        Player player = session.getPlayer();
        if (player.isTeleporting()) return null;

        player.getHitbox(feet);
        String here = session.getArea().getName();
        for (Portal portal : new Portal[] { blue, orange }) {
            if (portal.getAreaName().equals(here) && portal.getTouchArea(touch).overlaps(feet)) {
                return portal;
            }
        }
        return null;
    }

    private void teleport(Portal from, Portal to) {
        Player player = session.getPlayer();
        player.beginTeleport();
        // little clip cut from the portal track
        session.getAudio().play(Assets.SFX_TELEPORT, 1f, 0.1f);
        cooldown = TELEPORT_COOLDOWN;
        standingOn = null;

        to.getCentre(exit);
        float x = exit.x - player.getWidth() / 2f;
        float y = exit.y - EXIT_NUDGE;

        if (to.getAreaName().equals(from.getAreaName())) {
            player.setPosition(x, y);
        } else {
            session.enterAt(to.getAreaName(), x, y);
        }

        // one use only, both shut behind u so u have to recast them (was way too op otherwise)
        from.close();
        to.close();
        blue = null;
        orange = null;
    }

    public void draw(SpriteBatch batch) {
        Animation<TextureRegion> prompt = session.getPrompt();
        if (standingOn == null || prompt == null) return;

        batch.setColor(1f, 1f, 1f, 1f);
        TextureRegion icon = prompt.getKeyFrame(pulseTime, true);
        float iw = icon.getRegionWidth();
        float ih = icon.getRegionHeight();
        float bob = (float) Math.sin(pulseTime * PROMPT_BOB_SPEED) * PROMPT_BOB;
        Vector2 pos = standingOn.getPosition();
        batch.draw(icon, pos.x + standingOn.getWidth() / 2f - iw / 2f, pos.y + standingOn.getHeight() + PROMPT_GAP + bob, iw, ih);
    }

    /** both colours exist and have finished opening */
    public boolean isReady() {
        return blue != null && orange != null && blue.isOpen() && orange.isOpen();
    }

    private Portal partner(Portal portal) {
        return portal == blue ? orange : blue;
    }

    public Portal get(Portal.Colour colour) {
        return colour == Portal.Colour.BLUE ? blue : orange;
    }
}
