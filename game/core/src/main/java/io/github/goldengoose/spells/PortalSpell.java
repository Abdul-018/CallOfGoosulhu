package io.github.goldengoose.spells;

import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.world.GameSession;
import com.badlogic.gdx.graphics.Color;


// New code
/**
 * portal spell for the tome. up/down arrows swap between blue n orange, cast it and a portal of that
 * colour pops up where u click. stand on one, hit E, out the other one u go
 */
public class PortalSpell extends Spell {
    private Portal.Colour colour;

    public PortalSpell(GameSession session, Assets assets) {
        super(session, assets);

        name = "Portal";
        color = Color.BLUE;
        castSound = Assets.SFX_ELDER_SIGN_SPELL;
        description = "Tear open a blue and an orange portal. Stand on one and press E to step out of the other.";
        range = 120f;
        cooldown = 4.5f*(GameSession.difficulty_multiplier);
        setColour(Portal.Colour.BLUE);
    }

    public void setColour(Portal.Colour colour) {
        this.colour = colour;
        texture = assets.getTexture(colour == Portal.Colour.BLUE ? Assets.PORTAL_SPELL_BLUE : Assets.PORTAL_SPELL_ORANGE);
    }

    public Portal.Colour getColour() {
        return colour;
    }

    @Override
    protected void triggerEffect(Vector2 worldPos) {
        session.getPortals().place(colour, worldPos);
    }
}
