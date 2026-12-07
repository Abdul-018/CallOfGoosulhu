package io.github.goldengoose.player;

import java.util.ArrayList;

public class Inventory {
    
    public static final int SIZE = 5;
    public static int currentItemIndex = 0;

    private ArrayList<String> inventory;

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

    private boolean isEmpty(){
        if (inventory.size() == 0){
            return true;
        }else{
            return false;
        }
    }

    public void pickup(String item){
        if (!isFull()){
            inventory.add(null);
        }
    }

    public void remove(int index){
        if (!isEmpty()){
            inventory.remove(index);
        }
    }

    public String getItem(){
        if (currentItemIndex <= SIZE && !isEmpty() &&inventory.get(currentItemIndex) != null){
            return inventory.get(currentItemIndex);
        }else{
            return null;
        }
    }

    public void printItems(){
        for (String x : inventory){
            System.out.println(x);
        }
    }

    public void cycleInventory(){
        currentItemIndex += 1;
        if (currentItemIndex >= SIZE){
            currentItemIndex-=SIZE;
        }

    }
}


