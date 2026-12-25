package io.github.goldengoose.spells;

import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.goose.Goose;
import io.github.goldengoose.world.GameSession;
import com.badlogic.gdx.graphics.Color;

// New code
/**
 * purification spell, click goose to make it friendly
 */
public class PurificationSpell extends Spell {
    // how close u have to click to a goose
    private static final float PICK_RADIUS = 20f;

    private final Vector2 gooseCentre = new Vector2();
    private Goose target;

    public PurificationSpell(GameSession session, Assets assets) {
        super(session, assets);

        texture = assets.getTexture(Assets.PURIFICATION_SPELL);
        name = "Purification";
        color = Color.WHITE;
        
        castSound = Assets.SFX_ELDER_SIGN_SPELL;
        description = "Call down a beam of light on a goose. It becomes a normal goose again and never chases you.";
        range = 120f;
        cooldown = 45f;
    }

    @Override
    public boolean activate(Vector2 worldPos) {
        target = null;
        float closest = PICK_RADIUS * PICK_RADIUS;
        for (Goose goose : session.getWorld().getGeese()) {
            if (goose.isPurified()) continue;
            float dist2 = goose.getCentre(gooseCentre).dst2(worldPos);
            if (dist2 <= closest) {
                closest = dist2;
                target = goose;
            }
        }

        // missed, dont use up the cooldown
        if (target == null) {
            session.getAudio().play(Assets.SFX_SPELL_FAIL, 0.6f, 0f);
            return false;
        }

        // range gets checked against the goose not where u clicked
        boolean cast = super.activate(target.getCentre(gooseCentre));
        target = null;
        return cast;
    }

    @Override
    protected void triggerEffect(Vector2 worldPos) {
        target.trap(0.6f);
        session.getWorld().addEntity(new PurificationBeam(target, assets.getTexture(Assets.PURIFICATION_BEAM)));
    }
}
