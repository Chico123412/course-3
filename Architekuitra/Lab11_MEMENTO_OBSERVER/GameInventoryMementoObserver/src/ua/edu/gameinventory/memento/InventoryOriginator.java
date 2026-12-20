package ua.edu.gameinventory.memento;

import java.util.List;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;

/**
 * Створює знімки інвентарю та відновлює його стан.
 */
public class InventoryOriginator {

    /** Інвентар, стан якого контролюється. */
    private final Inventory inventory;

    /**
     * Створює власника стану.
     *
     * @param inventory інвентар
     */
    public InventoryOriginator(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Створює знімок поточного стану.
     *
     * @return новий знімок
     */
    public InventoryMemento save() {
        System.out.println("Memento: стан інвентарю збережено");
        return new InventoryMemento(inventory.getItems());
    }

    /**
     * Відновлює інвентар зі знімка.
     *
     * @param memento збережений стан
     */
    public void restore(InventoryMemento memento) {
        List<Item> currentItems = inventory.getItems();
        for (Item item : currentItems) {
            inventory.removeItem(item.getName());
        }

        for (Item item : memento.getSavedItems()) {
            inventory.addItem(item);
        }

        System.out.println("Memento: стан інвентарю відновлено");
    }

    /**
     * Повертає інвентар власника стану.
     *
     * @return інвентар
     */
    public Inventory getInventory() {
        return inventory;
    }
}
