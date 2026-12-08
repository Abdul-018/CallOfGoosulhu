package io.github.goldengoose.player;

import java.util.ArrayList;

import com.badlogic.gdx.graphics.Texture;

public class Inventory {
    static public class Item{
        static private final Texture empty = new Texture("empty.png");
        public Item() {
        }
        public Texture getTexture(){
            return empty;
        }
        public boolean useItem(){
            return false;
            // return true if used up and to be deleted
        }
    }
    public static final int SIZE = 5;
    public static int currentItemIndex = 0;

    private ArrayList<Item> inventory;

    public Inventory(){
        inventory = new ArrayList<>();
    }

    private boolean isFull(){
        return (inventory.size()>=SIZE);
    }

    private boolean isEmpty(){
        return inventory.isEmpty();
    }

    public void pickup(String item){
        if (!isFull()){
            inventory.add(null);
        }
    }

    public void remove(int index){
        if (!isEmpty()){
            inventory.remove(index);
            if (index<=currentItemIndex && currentItemIndex > 0){
                currentItemIndex-=1;
            }
        }
    }

    public void useItem(){
        if (currentItemIndex < inventory.size() && inventory.get(currentItemIndex) != null){
            Item t = inventory.get(currentItemIndex);
            if (t.useItem()){
                remove(currentItemIndex);
            }
        }
    }

    public Item getItem(){
        if (currentItemIndex < inventory.size() && inventory.get(currentItemIndex) != null){
            return inventory.get(currentItemIndex);
        }else{
            return null;
        }
    }

    public void printItems(){
        for (Item x : inventory){
            System.out.println(x);
        }
    }

    public ArrayList<Item> getInventory(){
        return inventory;
    }
    public void cycleInventory(){
        currentItemIndex += 1;
        if (currentItemIndex >= SIZE){
            currentItemIndex-=SIZE;
        }

    }
}


