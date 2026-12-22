package io.github.goldengoose.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import io.github.goldengoose.assets.Assets;
import io.github.goldengoose.audio.AudioManager;
import io.github.goldengoose.player.Inventory;
import io.github.goldengoose.world.GameSession;
import io.github.goldengoose.world.GameWorld;

public final class ItemSpawner {
    public static final String LAYER_NAME = "Item Spawns";

    private static final float EASY_SPAWN = 1.0f;
    private static final float MEDIUM_SPAWN = 0.7f;
    private static final float HARD_SPAWN = 0.35f;

    private static final float HALF_PICKUP = 16f;

    private static final int LANTERN = 0;
    private static final int TELE_PEARL = 1;
    private static final int FRIED_FISH = 2;
    private static final int COFFEE = 3;
    private static final int SOUL_BOOTS = 4;
    private static final int REGULAR_KINDS = 4;

    private ItemSpawner() {}

    public static void spawn(TiledMap map, GameWorld world, GameSession session, Assets assets) {
        MapLayer layer = map.getLayers().get(LAYER_NAME);
        if (layer == null) return;

        List<Vector2> points = new ArrayList<>();
        for (MapObject object : layer.getObjects()) {
            Float x = object.getProperties().get("x", Float.class);
            Float y = object.getProperties().get("y", Float.class);
            if (x != null && y != null) points.add(new Vector2(x - HALF_PICKUP, y - HALF_PICKUP));
        }
        if (points.isEmpty()) return;

        List<Integer> firstKinds = new ArrayList<>();
        if (session.claimUniqueItem(SoulBoots.ID)) firstKinds.add(SOUL_BOOTS);
        for (int kind = 0; kind < REGULAR_KINDS; kind++) firstKinds.add(kind);

        float spawnFraction;
        if (GameSession.difficulty == GameSession.Difficulty.EASY){
            spawnFraction = EASY_SPAWN;
        }else if (GameSession.difficulty == GameSession.Difficulty.MEDIUM){
            spawnFraction = MEDIUM_SPAWN;
        }else{
            spawnFraction = HARD_SPAWN;
        }


        Collections.shuffle(points);
        int count = MathUtils.clamp(Math.round(points.size() * spawnFraction), Math.min(firstKinds.size(), points.size()), points.size());
        for (int i = 0; i < count; i++) {
            int kind = i < firstKinds.size() ? firstKinds.get(i) : MathUtils.random(REGULAR_KINDS - 1);
            world.addEntity(createItem(kind, points.get(i), session, assets));
        }
    }

    private static Item createItem(int kind, Vector2 pos, GameSession session, Assets assets) {
        Inventory inventory = session.getInventory();
        AudioManager audio = session.getAudio();
        switch (kind) {
            case LANTERN:
                return new Lantern.LanternItem(pos, inventory, audio, session);
            case TELE_PEARL:
                return new TelePearl.TelePearlItem(pos, inventory, audio, session);
            case FRIED_FISH:
                return new FriedFish(pos, assets.getTexture(Assets.FRIED_FISH), assets.getTexture(Assets.FRIED_FISH_SHEET), inventory, audio, session);
            case COFFEE:
                return new CoffeeMug(pos, assets.getTexture(Assets.COFFEE), assets.getTexture(Assets.COFFEE_SHEET), inventory, audio);
            default:
                return new SoulBoots(pos, assets.getTexture(Assets.SOUL_BOOTS), inventory, audio);
        }
    }
}
