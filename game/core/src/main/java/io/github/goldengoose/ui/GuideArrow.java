package io.github.goldengoose.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.player.Player;
import io.github.goldengoose.world.Area;
import io.github.goldengoose.world.Door;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.KeyState;

// New code
// arrow above the player on easy mode pointing where to go
public class GuideArrow {
    TextureRegion arrow;
    float time = 0;

    public GuideArrow(Assets assets) {
        arrow = TextureRegion.split(assets.getTexture(Assets.PAGE_ARROW_RIGHT), 16, 16)[0][0];
    }

    public void draw(SpriteBatch batch, GameSession session, float delta) {
        if (GameSession.difficulty != GameSession.Difficulty.EASY) return;
        time += delta;

        Area area = session.getArea();
        KeyState key = session.getKeyState();
        Rectangle target;

        // keycard, then the magnetiser in ron cooke, then the portal in ian wand
        if (area.getName().contains("Outside")) {
            if (key == KeyState.NONE) {
                target = area.getMapRect("Spawns", "keyCard");
            } else if (key == KeyState.UNMAGNETISED) {
                target = findDoor(area, "Ron_Cooke");
            } else {
                target = findDoor(area, "Ian_Wand");
            }
        } else if (area.getName().contains("Ron_Cooke") && key == KeyState.UNMAGNETISED) {
            target = area.getMapRect("Interactables", "keycard_magnetiser");
        } else if (area.getName().contains("Ian_Wand") && key == KeyState.MAGNETISED) {
            target = area.getPortal();
        } else {
            target = findDoor(area, "Outside");
        }
        if (target == null) return;

        Player player = session.getPlayer();
        float px = player.getPosition().x + player.getWidth()/2;
        float py = player.getPosition().y + player.getHeight()/2;
        float tx = target.x + target.width/2;
        float ty = target.y + target.height/2;

        if (Math.abs(tx - px) < 30 && Math.abs(ty - py) < 30) return;

        float angle = new Vector2(tx - px, ty - py).angleDeg();
        float bob = MathUtils.sin(time*3)*2;

        batch.setColor(1, 1, 1, 0.6f);
        batch.draw(arrow, px - 8, player.getPosition().y + player.getHeight() + 8 + bob, 8, 8, 16, 16, 1, 1, angle);
        batch.setColor(Color.WHITE);
    }

    Rectangle findDoor(Area area, String name) {
        for (Door door : area.getDoors()) {
            if (door.targetArea().contains(name)) return door.bounds();
        }
        return null;
    }
}
