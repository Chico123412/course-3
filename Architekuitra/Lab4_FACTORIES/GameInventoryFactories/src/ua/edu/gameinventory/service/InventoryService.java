package ua.edu.gameinventory.service;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.repository.InventoryReader;
import ua.edu.gameinventory.repository.InventoryWriter;

/**
 * Координує операції з інвентарем персонажа.
 *
 * Клас залежить від абстракцій InventoryReader
 * та InventoryWriter, а не від конкретного способу
 * збереження. Це відповідає Dependency Inversion
 * Principle.
 */
public class InventoryService {

    /**
     * Абстракція для читання інвентарів.
     */
    private final InventoryReader inventoryReader;

    /**
     * Абстракція для збереження інвентарів.
     */
    private final InventoryWriter inventoryWriter;

    /**
     * Створює сервіс із окремими залежностями
     * для читання та запису.
     *
     * @param inventoryReader компонент читання
     * @param inventoryWriter компонент запису
     */
    public InventoryService(
            InventoryReader inventoryReader,
            InventoryWriter inventoryWriter
    ) {
        this.inventoryReader = inventoryReader;
        this.inventoryWriter = inventoryWriter;
    }

    /**
     * Додає предмет до інвентарю персонажа.
     *
     * @param character персонаж
     * @param item предмет
     * @return {@code true}, якщо предмет додано
     */
    public boolean addItem(
            GameCharacter character,
            Item item
    ) {
        return character.getInventory().addItem(item);
    }

    /**
     * Видаляє предмет з інвентарю.
     *
     * @param character персонаж
     * @param itemName назва предмета
     * @return видалений предмет або {@code null}
     */
    public Item removeItem(
            GameCharacter character,
            String itemName
    ) {
        return character
                .getInventory()
                .removeItem(itemName);
    }

    /**
     * Використовує предмет персонажа.
     *
     * @param character персонаж
     * @param itemName назва предмета
     */
    public void useItem(
            GameCharacter character,
            String itemName
    ) {
        character.useItem(itemName);
    }

    /**
     * Виводить інвентар персонажа.
     *
     * @param character персонаж
     */
    public void showInventory(GameCharacter character) {
        character.getInventory().showItems();
    }

    /**
     * Зберігає інвентар через абстракцію запису.
     *
     * @param character персонаж
     */
    public void saveInventory(GameCharacter character) {
        inventoryWriter.save(
                character.getName(),
                character.getInventory()
        );
    }

    /**
     * Знаходить інвентар через абстракцію читання
     * та виводить його в консоль.
     *
     * @param characterName ім'я персонажа
     */
    public void showSavedInventory(String characterName) {
        Inventory inventory =
                inventoryReader.findByCharacterName(
                        characterName
                );

        if (inventory == null) {
            System.out.println(
                    "Збережений інвентар персонажа \""
                            + characterName
                            + "\" не знайдено."
            );
            return;
        }

        System.out.println(
                "\nЗбережений інвентар персонажа \""
                        + characterName + "\":"
        );

        inventory.showItems();
    }
}