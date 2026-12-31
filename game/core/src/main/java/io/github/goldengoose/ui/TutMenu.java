package io.github.goldengoose.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.assets.CogFonts;
import io.github.goldengoose.util.Utilities;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * The tutorial book, opened with the ? button on the main menu and pause menu. Two pages covering
 * controls, the goal, mechanics and things to watch out for. Switch pages with the arrow keys.
 */
public class TutMenu {
    private static final float SCALE_X = 6f;
    private static final float SCALE_Y = 4.5f;
    private static final float LEFT_PAGE_X = 12f;
    private static final float PAGE_X = 51f;
    private static final float PAGE_Y = 18f;
    private static final float PAGE_WIDTH = 28f;
    private static final float PAGE_HEIGHT = 46f;
    private static final float PAGE_PADDING = 2f;
    private static final Color INK = new Color(0.23f, 0.15f, 0.2f, 1f);
    private static final Color INK_FADED = new Color(0.23f, 0.15f, 0.2f, 0.4f);

    private final BitmapFont titleFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 22);
    private final BitmapFont bodyFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 12);
    private final BitmapFont arrowFont = Utilities.createUiFont(CogFonts.UNCIALANTIQUA, 20);
    private final GlyphLayout layout = new GlyphLayout();

    private final Texture texture;
    private final PageArrows pageArrows;
    private boolean open = false;
    private int currentPage = 0;
    private static final int MAX_PAGES = 2;

    public TutMenu(Texture texture, Assets assets) {
        this.texture = texture;
        pageArrows = new PageArrows(assets);
    }

    public void setOpen(boolean open) {
        this.open = open;
        if (open) currentPage = 0;
        else pageArrows.hide();
    }
    public boolean isOpen() { return open; }

    public void update() {
        if (!open) return;
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && currentPage < MAX_PAGES - 1) {
            currentPage++;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && currentPage > 0) {
            currentPage--;
        }
    }

    public void draw(SpriteBatch batch, Viewport hud) {
        if (!open) return;

        update();
        currentPage = Math.max(0, Math.min(MAX_PAGES - 1, currentPage + pageArrows.clicked(hud)));

        float screenWidth = hud.getWorldWidth();
        float screenHeight = hud.getWorldHeight();

        float width = texture.getWidth() * SCALE_X;
        float height = texture.getHeight() * SCALE_Y;

        float x = (screenWidth - width) / 2f;
        float y = (screenHeight - height) / 2f;

        batch.flush();
        ScreenUtils.clear(Color.BLACK);
        batch.draw(texture, x, y, width, height);

        float pageWidth = (PAGE_WIDTH - PAGE_PADDING * 2) * SCALE_X;
        float pageTop = y + (PAGE_Y + PAGE_HEIGHT - PAGE_PADDING) * SCALE_Y;
        float pageBottom = y + (PAGE_Y + PAGE_PADDING) * SCALE_Y;

        float leftPageX = x + (LEFT_PAGE_X + PAGE_PADDING) * SCALE_X;
        float rightPageX = x + (PAGE_X + PAGE_PADDING) * SCALE_X;

        pageArrows.layout(x, y);
        pageArrows.draw(batch, hud, currentPage > 0, currentPage < MAX_PAGES - 1);
        Rectangle next = pageArrows.getNextBounds();
        float counterX = next.x - 6f - pageWidth;
        float counterY = next.y + (next.height + arrowFont.getCapHeight()) / 2f;
        float textBottom = pageArrows.getTop() + 4f;

        if (currentPage == 0) {
            layout.setText(titleFont, "Controls", INK, pageWidth, Align.center, true);
            titleFont.draw(batch, layout, leftPageX, pageTop);
            float leftBodyTop = pageTop - layout.height - 6f;
        
            String[] controls = {
                "Move Up",
                "Move Left",
                "Move Down",
                "Move Right",
                "Open Spell Wheel",
                "Use Spell",
                "Change Slot",
                "Use Item",
                "Pause",
                "Open Help Menu",
                "Open Map"
            };
            
            String[] keybinds = {
                "W", "A", "S", "D", "TAB", "LMB", "1/2/3", "RMB", "P/ESC", "H", "M"
            };

            bodyFont.getData().setLineHeight(25);

            bodyFont.setColor(INK);
            float startY = (leftBodyTop + pageBottom) / 2f + 80;
            float spacing = Math.min(18, (startY - textBottom - bodyFont.getCapHeight()) / (controls.length - 1));

            for (int i = 0; i< controls.length; i++){
                float yPos = startY -(i*spacing);
                
                layout.setText(bodyFont, controls[i]);
                float nameWidth = layout.width;

                layout.setText(bodyFont, keybinds[i]);

                float keybindWidth = layout.width;

                bodyFont.draw(batch, controls[i], leftPageX, yPos);

                float keyX = leftPageX + pageWidth - keybindWidth;

                bodyFont.draw(batch, keybinds[i], keyX, yPos);

                float dotsStart = leftPageX + nameWidth + 5;
                float dotsEnd = keyX -5;

                String dots = ". . . . . . . . . . . . . . .";
                layout.setText(bodyFont, dots);

                while(layout.width > dotsEnd-dotsStart && !dots.isEmpty()){
                    if (dots.length() <= 4){
                        dots = "";
                        break;
                    }

                    dots = dots.substring(0, dots.length()-4);
                    layout.setText(bodyFont, dots);

                }
                bodyFont.draw(batch, dots, dotsStart, yPos);

            }



            layout.setText(titleFont, "Goal", INK, pageWidth, Align.center, true);
            titleFont.draw(batch, layout, rightPageX, pageTop);
            float rightBodyTop = pageTop - layout.height - 6f;

            bodyFont.getData().setLineHeight(25);
            String goal = "\nExplore the campus\n---\nDisperse geese using spells\n---\nStay away from geese to avoid losing patience\n---\nFind an escape portal before the timer runs out";
            layout.setText(bodyFont, goal, INK, pageWidth, Align.center, true);
            bodyFont.draw(batch, layout, rightPageX, (rightBodyTop + textBottom + layout.height) / 2f);

            arrowFont.setColor(INK);
            arrowFont.draw(batch, "1/2", counterX, counterY, pageWidth, Align.right, false);

        } else if (currentPage == 1) {
            layout.setText(titleFont, "Mechanics", INK, pageWidth, Align.center, true);
            titleFont.draw(batch, layout, leftPageX, pageTop);
            float leftBodyTop = pageTop - layout.height - 6f;

            String mechanics = "Tall Grass:\nPrevents you from being spotted by geese\n\nMud Puddles:\nSlows player movement speed\n\nEnraged Geese:\nUsing spells on them leads to a swarm of geese!";
            layout.setText(bodyFont, mechanics, INK, pageWidth, Align.center, true);
            bodyFont.draw(batch, layout, leftPageX, (leftBodyTop + textBottom + layout.height) / 2f);

            String mechanics2 = "Items:\nFind items and spend score to acquire new abilities!\n\nInventory Locking:\nWatch where you step! A wrong foot leads to a locked inventory!\n\nSpell Lock:\nLook out! A wrong step leads to spells locking and cooldowns resetting!";
            layout.setText(bodyFont, mechanics2, INK, pageWidth, Align.center, true);
            bodyFont.draw(batch, layout, rightPageX, (leftBodyTop+25 + textBottom + layout.height) / 2f);

            arrowFont.setColor(INK);
            arrowFont.draw(batch, "2/2", counterX, counterY, pageWidth, Align.right, false);
        }

        arrowFont.setColor(Color.WHITE);
    }

    public void dispose() {
        titleFont.dispose();
        bodyFont.dispose();
        arrowFont.dispose();
    }
}
