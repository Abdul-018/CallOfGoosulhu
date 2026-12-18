package io.github.goldengoose.spells;

import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.GameWorld;
import com.badlogic.gdx.graphics.Color;


/**
 * The Elder Sign spell in the tome. Casting it places an ElderSign where the player clicks.
 */
public class ElderSignSpell extends Spell {

    public ElderSignSpell(GameSession session, Assets assets) {
        super(session, assets);

        texture = assets.getTexture(Assets.ELDER_SIGN_SPELL);
        name = "Elder Sign";
        color = Color.YELLOW;                  
        castSound = Assets.SFX_ELDER_SIGN_SPELL;
        description = "Inscribe a dispersing circle on the ground. Geese flee the symbol until it fades.";
        range = 120f;
        cooldown = 15f*(GameSession.difficulty_multiplier);
    }

    @Override
    protected void triggerEffect(Vector2 worldPos) {
        session.getWorld().addEntity(new ElderSign(worldPos, assets.getTexture(Assets.ELDER_SIGN), session.getAudio()));
    }
}
