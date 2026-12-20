package ua.edu.gameinventory.mediator;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;

/**
 * Виконує операції інвентарю за командами посередника.
 */
public class InventoryComponent extends GameComponent {

    /** Інвентар, яким керує компонент. */
    private final Inventory inventory;

    /**
     * Створює компонент інвентарю.
     *
     * @param inventory інвентар
     */
    public InventoryComponent(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Додає предмет.
     *
     * @param item предмет
     * @return результат додавання
     */
    public boolean add(Item item) {
        return inventory.addItem(item);
    }

    /**
     * Використовує предмет через персонажа.
     *
     * @param character персонаж
     * @param item предмет
     */
    public void use(GameCharacter character, Item item) {
        character.useItem(item.getName());
    }

    /** Виводить вміст інвентарю. */
    public void show() {
        inventory.showItems();
    }
}
