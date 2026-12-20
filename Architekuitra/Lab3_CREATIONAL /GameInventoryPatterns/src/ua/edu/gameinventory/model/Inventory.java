package ua.edu.gameinventory.model;

import java.util.ArrayList;
import java.util.List;

public class Inventory {


    private final List<Item> items;


    private final int capacity;


    public Inventory(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Місткість інвентарю повинна бути більшою за нуль"
            );
        }

        this.capacity = capacity;
        this.items = new ArrayList<>();
    }


    public boolean addItem(Item item) {
        if (isFull()) {
            System.out.println(
                    "Неможливо додати \"" + item.getName()
                            + "\": інвентар заповнений."
            );
            return false;
        }

        items.add(item);

        System.out.println(
                "Предмет \"" + item.getName()
                        + "\" додано до інвентарю."
        );

        return true;
    }


    public Item removeItem(String itemName) {
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);

            if (item.getName().equalsIgnoreCase(itemName)) {
                items.remove(i);

                System.out.println(
                        "Предмет \"" + item.getName()
                                + "\" видалено з інвентарю."
                );

                return item;
            }
        }

        System.out.println(
                "Предмет \"" + itemName + "\" не знайдено."
        );

        return null;
    }


    public Item findItem(String itemName) {
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }

        return null;
    }


    public boolean isFull() {
        return items.size() >= capacity;
    }


    public int getItemCount() {
        return items.size();
    }


    public int getCapacity() {
        return capacity;
    }


    public double getTotalWeight() {
        double totalWeight = 0;

        for (Item item : items) {
            totalWeight += item.getWeight();
        }

        return totalWeight;
    }


    public List<Item> getItems() {
        return List.copyOf(items);
    }


    public void showItems() {
        System.out.println("\nВміст інвентарю:");

        if (items.isEmpty()) {
            System.out.println("Інвентар порожній.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            System.out.println(
                    (i + 1) + ". " + items.get(i)
            );
        }

        System.out.println(
                "Зайнято місць: " + items.size()
                        + "/" + capacity
        );

        System.out.println(
                "Загальна вага: " + getTotalWeight()
        );
    }
}