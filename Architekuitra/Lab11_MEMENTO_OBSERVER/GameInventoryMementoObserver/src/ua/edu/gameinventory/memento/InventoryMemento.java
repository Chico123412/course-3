package ua.edu.gameinventory.memento;

import java.util.ArrayList;
import java.util.List;
import ua.edu.gameinventory.model.Item;

/**
 * Незмінно зберігає копію стану інвентарю.
 */
public final class InventoryMemento {

    /** Копії предметів у момент збереження. */
    private final List<Item> savedItems;

    /**
     * Створює знімок стану.
     *
     * @param items предмети для збереження
     */
    public InventoryMemento(List<Item> items) {
        this.savedItems = copyItems(items);
    }

    /**
     * Повертає незалежні копії збережених предметів.
     *
     * @return копії предметів
     */
    public List<Item> getSavedItems() {
        return copyItems(savedItems);
    }

    /**
     * Створює глибокі копії предметів.
     *
     * @param items предмети
     * @return новий список копій
     */
    private static List<Item> copyItems(List<Item> items) {
        List<Item> copies = new ArrayList<>();
        for (Item item : items) {
            copies.add(item.copy());
        }
        return List.copyOf(copies);
    }
}
