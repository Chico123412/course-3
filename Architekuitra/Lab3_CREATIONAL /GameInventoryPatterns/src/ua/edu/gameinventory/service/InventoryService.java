package ua.edu.gameinventory.service;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.repository.InventoryReader;
import ua.edu.gameinventory.repository.InventoryWriter;


public class InventoryService {


    private final InventoryReader inventoryReader;

    private final InventoryWriter inventoryWriter;


    public InventoryService(
            InventoryReader inventoryReader,
            InventoryWriter inventoryWriter
    ) {
        this.inventoryReader = inventoryReader;
        this.inventoryWriter = inventoryWriter;
    }

    public boolean addItem(
            GameCharacter character,
            Item item
    ) {
        return character.getInventory().addItem(item);
    }


    public Item removeItem(
            GameCharacter character,
            String itemName
    ) {
        return character
                .getInventory()
                .removeItem(itemName);
    }


    public void useItem(
            GameCharacter character,
            String itemName
    ) {
        character.useItem(itemName);
    }


    public void showInventory(GameCharacter character) {
        character.getInventory().showItems();
    }


    public void saveInventory(GameCharacter character) {
        inventoryWriter.save(
                character.getName(),
                character.getInventory()
        );
    }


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