package io.github.goldengoose.player;

import com.badlogic.gdx.Input;
import io.github.goldengoose.items.Item;
import io.github.goldengoose.world.Achievements;

import java.util.ArrayList;

// New code!

/**
 * The Inventory stores each item the player picks up.
 * Implemented as an ArrayList, storing instances of the Item class.
 * Contains methods for adding and using items.
 */

public class Inventory {
    
    public static final int SIZE = 3;
    public static int currentItemIndex = 0;

    private ArrayList<Item> inventory;
    private float lockTimer = 0f;

    public Inventory(){
        inventory = new ArrayList<>(SIZE);
    }

    private boolean isFull(){
        if (inventory.size() == SIZE){
            return true;
        }else{
            return false;
        }
    }

    public boolean hasSpace(){
        return !isFull() && !isLocked();
    }

    private boolean isEmpty(){
        if (inventory.size() == 0){
            return true;
        }else{
            return false;
        }
    }

    public boolean pickup(Item item){
        if (isLocked()) {
            return false;
        }
        if (!isFull() && item != null){
            inventory.add(item);
            return true;
        }
        return false;
    }

    public void remove(int index){
        if (!isEmpty() && index >= 0 && index < inventory.size()){
            inventory.remove(index);
            if (currentItemIndex >= inventory.size() && currentItemIndex > 0) {
                currentItemIndex--;
            }
        }
    }

    public Item getItem(){
        if (currentItemIndex >= 0 && currentItemIndex < inventory.size() && inventory.get(currentItemIndex) != null){
            return inventory.get(currentItemIndex);
        }else{
            return null;
        }
    }

    public Item getItemAt(int index) {
        if (index >= 0 && index < inventory.size()) {
            return inventory.get(index);
        }
        return null;
    }

    public boolean useCoffeeItem(Player player) {
        if (isLocked()) return false;
        Item item = getItem();
        if (item == null || player == null) return false;

        if (item.use(player)) {
            //NEW records when an item is used
            Achievements.recordItemUsed();
            if (item.isConsumable()) {
                remove(currentItemIndex);
            }
            return true;
        }
        return false;
    }

    public void lock(float seconds) {
        lockTimer = Math.max(lockTimer, seconds);
    }

    public boolean isLocked() {
        return lockTimer > 0f;
    }

    public float getLockTimeLeft() {
        return lockTimer;
    }

    // called every frame from GameSession so the lock runs out
    public void update(float delta) {
        if (lockTimer > 0f) {
            lockTimer -= delta;
        }
    }

    public void printItems(){
        for (Item x : inventory){
            System.out.println(x.getName());
        }
    }

    public void cycleInventory(){
        currentItemIndex += 1;
        if (currentItemIndex >= SIZE){
            currentItemIndex-=SIZE;
        }

    }

    public static boolean selectSlot(int index) {
        if (index < 0 || index >= SIZE) {
            return false;
        }
        currentItemIndex = index;
        return true;
    }

    // Keybinds for the inventory using numbers
    public static boolean selectByKey(int keycode) {
        if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_9) {
            int index = keycode - Input.Keys.NUM_1;
            return selectSlot(index);
        }
        return false;
    }
}