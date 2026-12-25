package io.github.goldengoose.spells;

import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.GameSession;
import com.badlogic.gdx.graphics.Color;


// New code
/**
 * invisibility spell for the tome. click anywhere and u vanish in a puff of smoke, geese cant see or
 * hear u till it wears off
 */
public class InvisibilitySpell extends Spell {

    public InvisibilitySpell(GameSession session, Assets assets) {
        super(session, assets);

        texture = assets.getTexture(Assets.INVISIBILITY_SPELL);
        name = "Invisibility";
        color = Color.PURPLE;
        castSound = Assets.SFX_ELDER_SIGN_SPELL;
        description = "Vanish in a puff of smoke. Geese can't see or hear you for 10 seconds.";
        // click anywhere, it all happens on the player anyway
        range = Float.POSITIVE_INFINITY;
        cooldown = 30f*(GameSession.difficulty_multiplier);
    }

    @Override
    protected void triggerEffect(Vector2 worldPos) {
        Player player = session.getPlayer();
        player.goInvisible();

        float feetX = player.getPosition().x + player.getWidth() / 2f;
        float feetY = player.getPosition().y;
        session.getWorld().addEntity(new InvisibilitySigil(feetX, feetY + 2f, assets.getTexture(Assets.INVISIBILITY_SIGIL)));
        session.getWorld().addEntity(new InvisibilitySmoke(feetX, feetY, player, assets.getTexture(Assets.INVISIBILITY_SMOKE)));
    }
}
