package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.Assets;

// New code
// page turn arrows for the books
public class PageArrows {
    private static final float SCALE_X = 6f;
    private static final float SCALE_Y = 4.5f;
    private static final float LEFT_PAGE_X = 12f;
    private static final float PAGE_X = 51f;
    private static final float PAGE_Y = 18f;
    private static final float PAGE_WIDTH = 28f;
    public static final float ARROW_SIZE = 48f;

    private static final int NORMAL = 0;
    private static final int HOVER = 1;
    private static final int PRESSED = 2;
    private static final int DISABLED = 3;

    private final TextureRegion[] left;
    private final TextureRegion[] right;
    private final Rectangle prevBounds = new Rectangle();
    private final Rectangle nextBounds = new Rectangle();
    private final Vector2 mouse = new Vector2();

    private boolean canPrev = false;
    private boolean canNext = false;
    private boolean handCursor = false;

    public PageArrows(Assets assets) {
        Texture leftTexture = assets.getTexture(Assets.PAGE_ARROW_LEFT);
        Texture rightTexture = assets.getTexture(Assets.PAGE_ARROW_RIGHT);
        leftTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rightTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        left = TextureRegion.split(leftTexture, 16, 16)[0];
        right = TextureRegion.split(rightTexture, 16, 16)[0];
    }

    public void layout(float bookX, float bookY) {
        float arrowY = bookY + (PAGE_Y - 1) * SCALE_Y;
        prevBounds.set(bookX + (LEFT_PAGE_X - 1) * SCALE_X, arrowY, ARROW_SIZE, ARROW_SIZE);
        nextBounds.set(bookX + (PAGE_X + PAGE_WIDTH + 1) * SCALE_X - ARROW_SIZE, arrowY, ARROW_SIZE, ARROW_SIZE);
    }

    public float getTop() { return prevBounds.y + ARROW_SIZE; }
    public Rectangle getNextBounds() { return nextBounds; }

    public void draw(SpriteBatch batch, Viewport viewport, boolean canPrev, boolean canNext) {
        this.canPrev = canPrev;
        this.canNext = canNext;
        updateMouse(viewport);

        boolean overPrev = canPrev && prevBounds.contains(mouse);
        boolean overNext = canNext && nextBounds.contains(mouse);
        setHand(overPrev || overNext);

        batch.draw(left[frame(canPrev, overPrev)], prevBounds.x, prevBounds.y, ARROW_SIZE, ARROW_SIZE);
        batch.draw(right[frame(canNext, overNext)], nextBounds.x, nextBounds.y, ARROW_SIZE, ARROW_SIZE);
    }

    public int clicked(Viewport viewport) {
        if (!Gdx.input.justTouched()) return 0;
        updateMouse(viewport);
        if (canPrev && prevBounds.contains(mouse)) return -1;
        if (canNext && nextBounds.contains(mouse)) return 1;
        return 0;
    }

    // gets rid of hand cursor once the arrows are gone
    public void hide() {
        canPrev = false;
        canNext = false;
        setHand(false);
    }

    private int frame(boolean enabled, boolean over) {
        if (!enabled) return DISABLED;
        if (over && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) return PRESSED;
        if (over) return HOVER;
        return NORMAL;
    }

    private void updateMouse(Viewport viewport) {
        mouse.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouse);
    }

    private void setHand(boolean hand) {
        if (hand == handCursor) return;
        handCursor = hand;
        Gdx.graphics.setSystemCursor(hand ? Cursor.SystemCursor.Hand : Cursor.SystemCursor.Arrow);
    }
}
