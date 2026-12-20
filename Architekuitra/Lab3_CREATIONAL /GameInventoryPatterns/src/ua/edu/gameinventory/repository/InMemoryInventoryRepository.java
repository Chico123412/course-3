package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

import java.util.HashMap;
import java.util.Map;


public class InMemoryInventoryRepository
        implements InventoryRepository {


    private final Map<String, Inventory> storage =
            new HashMap<>();


    public InMemoryInventoryRepository() {
    }


    @Override
    public void save(
            String characterName,
            Inventory inventory
    ) {
        storage.put(characterName, inventory);

        System.out.println(
                "Інвентар персонажа \"" + characterName
                        + "\" збережено в пам'яті."
        );
    }


    @Override
    public Inventory findByCharacterName(
            String characterName
    ) {
        return storage.get(characterName);
    }
}