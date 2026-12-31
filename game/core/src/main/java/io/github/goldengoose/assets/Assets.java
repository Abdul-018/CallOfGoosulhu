package io.github.goldengoose.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;

/**
 * Every file path the game loads (images, maps, music and sound effects) in one place. load() loads
 * them all once at start-up.
 */
public class Assets {
    //---------------------------------------------------------------------------------//
    // IMAGES
    //---------------------------------------------------------------------------------//
    public static final String GOOSE_WALK = "cthulhu_goose_walking.png";
    public static final String GOOSE_RUN = "cthulhu_goose_running.png";
    public static final String CORRUPTED_GOOSE_WALK = "corrupted_goose_walking.png";
    public static final String CORRUPTED_GOOSE_RUN = "corrupted_goose_running.png";
    public static final String ENRAGED_GOOSE_WALK = "enraged_goose_walking.png";
    public static final String ENRAGED_GOOSE_RUN = "enraged_goose_running.png";
    public static final String SKIN_1 = "Characters/skin_1.png";
    public static final String SKIN_2 = "Characters/skin_2.png";
    public static final String SKIN_3 = "Characters/skin_3.png";
    public static final String SKIN_4 = "Characters/skin_4.png";
    public static final String SKIN_1_BUTTON = "Characters/Skin_1_Button.png";
    public static final String SKIN_2_BUTTON = "Characters/Skin_2_Button.png";
    public static final String SKIN_3_BUTTON = "Characters/Skin_3_Button.png";
    public static final String SKIN_4_BUTTON = "Characters/Skin_4_Button.png";


    public static final String PENTAGRAM = "pentagram_sheet.png";
    public static final String ELDER_SIGN = "elder_sign_sheet.png";
    public static final String PENTAGRAM_SPELL = "pentagram_spell.png";
    public static final String ELDER_SIGN_SPELL = "elder_sign_spell.png";
    public static final String PORTAL_BLUE = "portal_blue_sheet.png";
    public static final String PORTAL_ORANGE = "portal_orange_sheet.png";
    public static final String PORTAL_SPELL_BLUE = "portal_spell_blue.png";
    public static final String PORTAL_SPELL_ORANGE = "portal_spell_orange.png";
    public static final String INVISIBILITY_SPELL = "invisibility_spell.png";
    public static final String INVISIBILITY_SIGIL = "invisibility_sigil_sheet.png";
    public static final String INVISIBILITY_SMOKE = "invisibility_smoke_sheet.png";
    public static final String INVISIBILITY_SHIMMER = "invisibility_shimmer_sheet.png";
    public static final String PURIFICATION_SPELL = "purification_spell.png";
    public static final String PURIFICATION_BEAM = "purification_beam_sheet.png";
    public static final String GOOSE_FRIENDLY_WALK = "friendly_goose_walking.png";
    public static final String GOOSE_FRIENDLY_RUN = "friendly_goose_running.png";
    public static final String GOOSE_HALO = "goose_halo_sheet.png";
    public static final String SPELL_TOME = "spell_tome_w_writing.png";
    public static final String SPELL_TOME_LOCKED = "spell_tome_w_writing_locked.png";
    public static final String SPELL_TOME_EMPTY = "spell_tome.png";
    public static final String PAGE_ARROW_LEFT = "ui/page_arrow_left_sheet.png";
    public static final String PAGE_ARROW_RIGHT = "ui/page_arrow_right_sheet.png";
    public static final String TUT_BUTTON = "tutorial-button.png";
    public static final String INTERACT_KEY = "events/interact_key.png";
    public static final String BREAD = "events/bread.png";
    public static final String COFFEE = "maps/Modern House/Modern House/Coffee.png";
    public static final String FRIED_FISH = "maps/Modern House/Modern House/Fried fish.png";
    public static final String SOUL_BOOTS = "soul_boots.png";
    public static final String LANTERN = "lantern32px.png";
    public static final String COFFEE_SHEET = "items/coffee_sheet.png";
    public static final String FRIED_FISH_SHEET = "items/fried_fish_sheet.png";
    public static final String LANTERN_SHEET = "items/lantern_sheet.png";
    public static final String LANTERN_WORLD_SHEET = "items/lantern_world_sheet.png";
    public static final String PEARL_SHEET = "pearl_idle_sheet.png";
    public static final String HOURGLASS_GLASS = "ui/hourglass_glass.png";
    public static final String HOURGLASS_FRAME = "ui/hourglass_frame.png";
    public static final String PATIENCE_FRAME = "ui/patience_frame.png";
    public static final String PATIENCE_FRAME_PROTECTED = "ui/patience_frame_protected.png";
    public static final String PATIENCE_EYES = "ui/patience_eye_sheet.png";
    public static final String KEYCARD = "ui/keycard.png";
    public static final String KEYCARD_MAGNETISED = "ui/keycard_magnetised.png";
    public static final String KEYCARD_ITEM = "keycard_item.png";   
    public static final String VIGNETTE_0 = "ui/vignette_0.png";
    public static final String VIGNETTE_1 = "ui/vignette_1.png";
    public static final String VIGNETTE_2 = "ui/vignette_2.png";
    public static final String TITLE_SCREEN = "ui/title_screen.png";
    public static final String DIFF_BUTTON = "difficulty-button.png";
    public static final String DIFFICULTY_MENU = "difficulty-menu.png";
    public static final String PLAY_BUTTON = "play-button.png";
    public static final String QUIT_BUTTON = "quit-button.png";
    public static final String INVENTORY_SLOT_1 = "ui/inventory-slot-1.png";
    public static final String INVENTORY_SLOT_2 = "ui/inventory-slot-2.png";
    public static final String INVENTORY_SLOT_3 = "ui/inventory-slot-3.png";

    public static final String INVENTORY_SLOT_SELECTED_1 = "ui/inventory-slot-selected-1.png";
    public static final String INVENTORY_SLOT_SELECTED_2 = "ui/inventory-slot-selected-2.png";
    public static final String INVENTORY_SLOT_SELECTED_3 = "ui/inventory-slot-selected-3.png";

    public static final String MAP = "map_2.png";
    public static final String RON_COOKE_INTERIOR = "ron_cooke_interior.png";
    public static final String IAN_WAND_INTERIOR = "ian_wand_interior.png";


    public static final String SHOP_POPUP = "ui/shop_popup.png";
    public static final String EASY_DIFFICULTY_ICON = "easy_difficulty_icon.png";
    public static final String MEDIUM_DIFFICULTY_ICON = "medium_difficulty_icon.png";
    public static final String HARD_DIFFICULTY_ICON = "hard_difficulty_icon.png";
    public static final String LEADERBOARD_BUTTON = "leaderboard-button.png";
    public static final String ACHIEVEMENTS_ICON = "achievements_icon.png";
    //---------------------------------------------------------------------------------//
    // ANIMATION
    //---------------------------------------------------------------------------------//
    public static final String BREAD_SPIN = "events/bread_spin.atlas";
    public static final String BREAD_DISPENSER = "events/bread_dispenser.atlas";


    //---------------------------------------------------------------------------------//
    // AUDIO
    //---------------------------------------------------------------------------------//

    // Placeholder file paths
    public static final String SFX_PENTAGRAM_TRIGGER = "audio/sfx/spells/spellTrigger.wav";
    public static final String SFX_ELDER_SIGN_SPELL = "audio/sfx/spells/spellTrigger.wav";
    public static final String SFX_SPELL_FAIL = "audio/sfx/spells/spellFail.wav";
    public static final String SFX_DISPENSER = "audio/sfx/breadDispense.wav";
    public static final String SFX_BREAD_DISPENSED = "audio/sfx/breadDispense.wav";
    public static final String SFX_KEYCARD_PICKUP = "audio/sfx/pickup.wav";
    public static final String SFX_DOOR = "audio/sfx/door.wav";
    public static final String SFX_SPLASH = "audio/sfx/bread_splash.wav";
    public static final String SFX_PORTAL_PULL = "pull.wav";
    public static final String SFX_PORTAL_OPEN = "audio/sfx/womanGasping.wav";
    public static final String SFX_TELEPORT = "audio/sfx/teleport.wav";
    public static final String SFX_PEARL_THROW = "audio/sfx/pearl_throw.wav";
    public static final String SFX_PEARL_LAND = "audio/sfx/teleported.wav";
    public static final String SFX_REVERSE_WHOOSH = "audio/sfx/reverse_whoosh.wav";

    public static final String MUSIC_OUTSIDE = "audio/music/outside.wav";
    public static final String MUSIC_IAN_WAND = "audio/music/ian_wand.wav";
    public static final String MUSIC_RON_COOKE = "audio/music/ron_cooke.wav";
    public static final String MUSIC_HAPPY_CUTSCENE = "audio/music/cutScene.wav";
    public static final String MUSIC_PORTAL_CUTSCENE = "audio/music/portal.wav";


    public static final String[] SFX_FOOTSTEPS = {
        "audio/sfx/footsteps/footstep1.wav",
        "audio/sfx/footsteps/footstep2.wav",
        "audio/sfx/footsteps/footstep3.wav",
        "audio/sfx/footsteps/footstep4.wav",
        "audio/sfx/footsteps/footstep5.wav",
        "audio/sfx/footsteps/footstep6.wav"
    };

    public static final String[] SFX_GRASS_RUSTLE = {
        "audio/sfx/bush_rustles/rustle1.wav",
        "audio/sfx/bush_rustles/rustle2.wav",
        "audio/sfx/bush_rustles/rustle3.wav",
        "audio/sfx/bush_rustles/rustle4.wav",
        "audio/sfx/bush_rustles/rustle5.wav",
        "audio/sfx/bush_rustles/rustle6.wav",
        "audio/sfx/bush_rustles/rustle7.wav",
    };

    public static String[] SFX_GOOSE_HONK = {
        "audio/sfx/honk/honk1.wav",
        "audio/sfx/honk/honk2.wav",
        "audio/sfx/honk/honk3.wav",
        "audio/sfx/honk/honk4.wav",
        "audio/sfx/honk/honk5.wav",
        "audio/sfx/honk/honk6.wav",
    };

    private static final String[] SOUNDS = {
        SFX_PENTAGRAM_TRIGGER, SFX_SPELL_FAIL, SFX_ELDER_SIGN_SPELL, SFX_DISPENSER, SFX_BREAD_DISPENSED, SFX_DOOR, SFX_SPLASH,
        SFX_PORTAL_OPEN, SFX_PORTAL_PULL, SFX_TELEPORT, SFX_PEARL_THROW, SFX_PEARL_LAND, SFX_REVERSE_WHOOSH
    };

    private static final String[] MUSIC_TRACKS = {
        MUSIC_OUTSIDE, MUSIC_IAN_WAND, MUSIC_RON_COOKE, MUSIC_PORTAL_CUTSCENE, MUSIC_HAPPY_CUTSCENE
    };


    public static final String CONFUSED_ICON = "question_mark.png";
    public static final String ALERT_ICON = "honk.png";
    public static final String GOOSE_NORMAL = "cutscene/goose_normal.png";
    public static final String PORTAL = "cutscene/portal.png";
    public static final String BUBBLE_WHAT = "cutscene/bubble_what.png";
    public static final String BUBBLE_COFFEE = "cutscene/bubble_coffee.png";
    private final AssetManager manager = new AssetManager();

    public void load() {
        manager.load(GOOSE_WALK, Texture.class);
        manager.load(GOOSE_RUN, Texture.class);
        manager.load(CORRUPTED_GOOSE_WALK, Texture.class);
        manager.load(CORRUPTED_GOOSE_RUN, Texture.class);
        manager.load(ENRAGED_GOOSE_WALK, Texture.class);
        manager.load(ENRAGED_GOOSE_RUN, Texture.class);
        manager.load(SKIN_1, Texture.class);
        manager.load(SKIN_2, Texture.class);
        manager.load(SKIN_3, Texture.class);
        manager.load(SKIN_4, Texture.class);


        manager.load(SKIN_1_BUTTON, Texture.class);
        manager.load(SKIN_2_BUTTON, Texture.class);
        manager.load(SKIN_3_BUTTON, Texture.class);
        manager.load(SKIN_4_BUTTON, Texture.class);


        manager.load(PENTAGRAM, Texture.class);
        manager.load(ELDER_SIGN, Texture.class);
        manager.load(PENTAGRAM_SPELL, Texture.class);
        manager.load(ELDER_SIGN_SPELL, Texture.class);
        manager.load(PORTAL_BLUE, Texture.class);
        manager.load(PORTAL_ORANGE, Texture.class);
        manager.load(PORTAL_SPELL_BLUE, Texture.class);
        manager.load(PORTAL_SPELL_ORANGE, Texture.class);
        manager.load(INVISIBILITY_SPELL, Texture.class);
        manager.load(INVISIBILITY_SIGIL, Texture.class);
        manager.load(INVISIBILITY_SMOKE, Texture.class);
        manager.load(INVISIBILITY_SHIMMER, Texture.class);
        manager.load(PURIFICATION_SPELL, Texture.class);
        manager.load(PURIFICATION_BEAM, Texture.class);
        manager.load(GOOSE_FRIENDLY_WALK, Texture.class);
        manager.load(GOOSE_FRIENDLY_RUN, Texture.class);
        manager.load(GOOSE_HALO, Texture.class);
        manager.load(SPELL_TOME, Texture.class);
        manager.load(SPELL_TOME_LOCKED, Texture.class);
        manager.load(SPELL_TOME_EMPTY, Texture.class);
        manager.load(PAGE_ARROW_LEFT, Texture.class);
        manager.load(PAGE_ARROW_RIGHT, Texture.class);
        manager.load(BREAD_DISPENSER, TextureAtlas.class);
        manager.load(INTERACT_KEY, Texture.class);
        manager.load(BREAD, Texture.class);
        manager.load(COFFEE, Texture.class);
        manager.load(FRIED_FISH, Texture.class);
        manager.load(SOUL_BOOTS, Texture.class);
        manager.load(LANTERN, Texture.class);
        manager.load(COFFEE_SHEET, Texture.class);
        manager.load(FRIED_FISH_SHEET, Texture.class);
        manager.load(LANTERN_SHEET, Texture.class);
        manager.load(LANTERN_WORLD_SHEET, Texture.class);
        manager.load(PEARL_SHEET, Texture.class);
        manager.load(BREAD_SPIN, TextureAtlas.class);
        manager.load(HOURGLASS_GLASS, Texture.class);
        manager.load(HOURGLASS_FRAME, Texture.class);
        manager.load(PATIENCE_FRAME, Texture.class);
        manager.load(PATIENCE_FRAME_PROTECTED, Texture.class);
        manager.load(PATIENCE_EYES, Texture.class);
        manager.load(KEYCARD, Texture.class);
        manager.load(KEYCARD_MAGNETISED, Texture.class);
        manager.load(KEYCARD_ITEM, Texture.class);
        manager.load(VIGNETTE_0, Texture.class);
        manager.load(VIGNETTE_1, Texture.class);
        manager.load(VIGNETTE_2, Texture.class);
        manager.load(CONFUSED_ICON, Texture.class);
        manager.load(ALERT_ICON, Texture.class);
        manager.load(GOOSE_NORMAL, Texture.class);
        manager.load(PORTAL, Texture.class);
        manager.load(BUBBLE_WHAT, Texture.class);
        manager.load(BUBBLE_COFFEE, Texture.class);
        manager.load(TITLE_SCREEN, Texture.class);
        manager.load(DIFF_BUTTON, Texture.class);
        manager.load(DIFFICULTY_MENU, Texture.class);
        manager.load(ACHIEVEMENTS_ICON, Texture.class);
        manager.load(PLAY_BUTTON, Texture.class);
        manager.load(QUIT_BUTTON, Texture.class);
        manager.load(INVENTORY_SLOT_1, Texture.class);
        manager.load(INVENTORY_SLOT_2, Texture.class);
        manager.load(INVENTORY_SLOT_3, Texture.class);

        manager.load(MAP, Texture.class);
        manager.load(RON_COOKE_INTERIOR, Texture.class);
        manager.load(IAN_WAND_INTERIOR, Texture.class);


        manager.load(INVENTORY_SLOT_SELECTED_1, Texture.class);
        manager.load(INVENTORY_SLOT_SELECTED_2, Texture.class);
        manager.load(INVENTORY_SLOT_SELECTED_3, Texture.class);

        manager.load(SHOP_POPUP, Texture.class);
        manager.load(EASY_DIFFICULTY_ICON, Texture.class);
        manager.load(MEDIUM_DIFFICULTY_ICON, Texture.class);
        manager.load(HARD_DIFFICULTY_ICON, Texture.class);
        
        loadAudio();
        manager.finishLoading();
    }

    public void loadAudio() {
        for (String path : SOUNDS) {
            if (Gdx.files.internal(path).exists()) {
                manager.load(path, Sound.class);
            }
        }
        for (String path : MUSIC_TRACKS) {
            if (Gdx.files.internal(path).exists()) {
                manager.load(path, Music.class);
            }
        }
        for (String path : SFX_FOOTSTEPS) {
            if (Gdx.files.internal(path).exists()) {
                manager.load(path, Sound.class);
            }
        }
        for (String path : SFX_GRASS_RUSTLE) {
            if (Gdx.files.internal(path).exists()) {
                manager.load(path, Sound.class);
            }
        }

        for (String path : SFX_GOOSE_HONK) {
            if (Gdx.files.internal(path).exists()) {
                manager.load(path, Sound.class);
            }
        }
    }

    // doesn't return an error if the sound's file path doesn't exist (for placeholder sounds)
    public Sound getSound(String path){
        return manager.isLoaded(path, Sound.class) ? manager.get(path, Sound.class) : null;
    }

    public Music getMusic(String path){
        return manager.isLoaded(path, Music.class) ? manager.get(path, Music.class) : null;
    }
    public Texture getTexture(String path) {
        return manager.get(path, Texture.class);
    }

    public TextureAtlas getAtlas(String path){
        return manager.get(path, TextureAtlas.class);
    }

    public void dispose() {
        manager.dispose();
    }
}