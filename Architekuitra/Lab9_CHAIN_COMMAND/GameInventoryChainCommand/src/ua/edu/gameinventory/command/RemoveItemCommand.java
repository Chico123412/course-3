package ua.edu.gameinventory.command;

import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;

/**
 * Інкапсулює операцію видалення предмета.
 */
public class RemoveItemCommand implements InventoryCommand {

    /** Інвентар-отримувач команди. */
    private final Inventory inventory;

    /** Назва предмета для видалення. */
    private final String itemName;

    /** Видалений предмет, необхідний для скасування. */
    private Item removedItem;

    /**
     * Створює команду видалення.
     *
     * @param inventory інвентар
     * @param itemName назва предмета
     */
    public RemoveItemCommand(Inventory inventory, String itemName) {
        this.inventory = inventory;
        this.itemName = itemName;
    }

    /** Видаляє предмет та запам'ятовує його. */
    @Override
    public void execute() {
        removedItem = inventory.removeItem(itemName);
    }

    /** Повертає видалений предмет до інвентарю. */
    @Override
    public void undo() {
        if (removedItem != null) {
            inventory.addItem(removedItem);
            removedItem = null;
            System.out.println("Команда: видалення скасовано");
        }
    }
}
