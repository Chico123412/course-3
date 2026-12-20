package ua.edu.gameinventory.iterator;

import ua.edu.gameinventory.model.Inventory;

/**
 * Надає ітератор для предметів заданого інвентарю.
 */
public class InventoryCollection {

    /** Інвентар, предмети якого потрібно обходити. */
    private final Inventory inventory;

    /**
     * Створює колекцію над інвентарем.
     *
     * @param inventory інвентар
     */
    public InventoryCollection(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Створює незалежний ітератор.
     *
     * @return новий ітератор предметів
     */
    public ItemIterator createIterator() {
        return new InventoryItemIterator(inventory.getItems());
    }
}
