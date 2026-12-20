package ua.edu.gameinventory.command;

import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;

/**
 * Інкапсулює операцію додавання предмета.
 */
public class AddItemCommand implements InventoryCommand {

    /** Інвентар-отримувач команди. */
    private final Inventory inventory;

    /** Предмет для додавання. */
    private final Item item;

    /** Ознака успішного виконання. */
    private boolean executed;

    /**
     * Створює команду додавання.
     *
     * @param inventory інвентар
     * @param item предмет
     */
    public AddItemCommand(Inventory inventory, Item item) {
        this.inventory = inventory;
        this.item = item;
    }

    /** Додає предмет до інвентарю. */
    @Override
    public void execute() {
        executed = inventory.addItem(item);
    }

    /** Видаляє раніше доданий предмет. */
    @Override
    public void undo() {
        if (executed) {
            inventory.removeItem(item.getName());
            executed = false;
            System.out.println("Команда: додавання скасовано");
        }
    }
}
