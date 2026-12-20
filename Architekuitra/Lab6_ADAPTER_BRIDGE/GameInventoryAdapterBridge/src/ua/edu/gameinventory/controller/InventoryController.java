package ua.edu.gameinventory.controller;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.service.InventoryService;

/**
 * Приймає зовнішні команди системи інвентарю
 * та передає їх відповідному сервісу.
 *
 * Клас реалізує принцип GRASP Controller,
 * оскільки координує обробку системних операцій,
 * не виконуючи бізнес-логіку самостійно.
 */
public class InventoryController {

    /**
     * Сервіс, який виконує операції з інвентарем.
     */
    private final InventoryService inventoryService;

    /**
     * Створює контролер із заданим сервісом.
     *
     * @param inventoryService сервіс інвентарю
     */
    public InventoryController(
            InventoryService inventoryService
    ) {
        this.inventoryService = inventoryService;
    }

    /**
     * Обробляє команду додавання предмета.
     *
     * @param character персонаж
     * @param item предмет для додавання
     */
    public void addItem(
            GameCharacter character,
            Item item
    ) {
        System.out.println(
                "\nКоманда: додати предмет \""
                        + item.getName() + "\""
        );

        inventoryService.addItem(character, item);
    }

    /**
     * Обробляє команду видалення предмета.
     *
     * @param character персонаж
     * @param itemName назва предмета
     */
    public void removeItem(
            GameCharacter character,
            String itemName
    ) {
        System.out.println(
                "\nКоманда: видалити предмет \""
                        + itemName + "\""
        );

        inventoryService.removeItem(character, itemName);
    }

    /**
     * Обробляє команду використання предмета.
     *
     * @param character персонаж
     * @param itemName назва предмета
     */
    public void useItem(
            GameCharacter character,
            String itemName
    ) {
        System.out.println(
                "\nКоманда: використати предмет \""
                        + itemName + "\""
        );

        inventoryService.useItem(character, itemName);
    }

    /**
     * Обробляє команду перегляду інвентарю.
     *
     * @param character персонаж
     */
    public void showInventory(GameCharacter character) {
        System.out.println("\nКоманда: показати інвентар");
        inventoryService.showInventory(character);
    }

    /**
     * Обробляє команду збереження інвентарю.
     *
     * @param character персонаж
     */
    public void saveInventory(GameCharacter character) {
        System.out.println("\nКоманда: зберегти інвентар");
        inventoryService.saveInventory(character);
    }

    /**
     * Обробляє команду перегляду збереженого інвентарю.
     *
     * @param characterName ім'я персонажа
     */
    public void showSavedInventory(String characterName) {
        System.out.println(
                "\nКоманда: показати збережений інвентар"
        );

        inventoryService.showSavedInventory(characterName);
    }
}