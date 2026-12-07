package io.github.goldengoose.player;

import java.util.ArrayList;

public class Inventory {
    
    public static final int SIZE = 5;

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

    public String getItem(int index){
        if (index <= SIZE && inventory.get(index) != null){
            return inventory.get(index);
        }else{
            return null;
        }
    }

    public void printItems(){
        for (String x : inventory){
            System.out.println(x);
        }
    }
}


