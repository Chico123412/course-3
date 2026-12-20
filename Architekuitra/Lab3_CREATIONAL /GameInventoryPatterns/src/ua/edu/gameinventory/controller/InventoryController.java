package ua.edu.gameinventory.controller;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.service.InventoryService;


public class InventoryController {


    private final InventoryService inventoryService;


    public InventoryController(
            InventoryService inventoryService
    ) {
        this.inventoryService = inventoryService;
    }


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


    public void showInventory(GameCharacter character) {
        System.out.println("\nКоманда: показати інвентар");
        inventoryService.showInventory(character);
    }


    public void saveInventory(GameCharacter character) {
        System.out.println("\nКоманда: зберегти інвентар");
        inventoryService.saveInventory(character);
    }


    public void showSavedInventory(String characterName) {
        System.out.println(
                "\nКоманда: показати збережений інвентар"
        );

        inventoryService.showSavedInventory(characterName);
    }
}