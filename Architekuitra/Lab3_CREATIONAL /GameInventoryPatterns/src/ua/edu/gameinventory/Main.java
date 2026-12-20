package ua.edu.gameinventory;

import ua.edu.gameinventory.config.GameSettings;
import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryReader;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.repository.InventoryWriter;
import ua.edu.gameinventory.service.InventoryService;

public class Main {

    private Main() {
    }


    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНА №3 ===");
        demonstrateSingleton();
        demonstratePrototype();
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    private static void demonstrateSingleton() {
        System.out.println("\n--- SINGLETON ---");

        GameSettings firstSettings = GameSettings.getInstance();
        GameSettings secondSettings = GameSettings.getInstance();

        firstSettings.setDifficulty("Висока");
        firstSettings.setSoundVolume(80);
        secondSettings.showSettings();

        System.out.println(
                "Обидві змінні посилаються на один об'єкт: "
                        + (firstSettings == secondSettings)
        );
    }

    private static void demonstratePrototype() {
        System.out.println("\n--- PROTOTYPE ---");

        InventoryRepository repository =
                new InMemoryInventoryRepository();
        InventoryReader reader = repository;
        InventoryWriter writer = repository;

        InventoryService service =
                new InventoryService(reader, writer);
        InventoryController controller =
                new InventoryController(service);

        GameCharacter character = new GameCharacter("Геральт", 6);

        Item swordPrototype = new Weapon(
                "Срібний меч", 3.5,
                "Меч для боротьби з чудовиськами", 45
        );
        Item armorPrototype = new Armor(
                "Обладунки відьмака", 7.2,
                "Легкі захисні обладунки", 30
        );
        Item potionPrototype = new Consumable(
                "Ластівка", 0.5,
                "Лікувальне зілля", 25
        );

        Item swordCopy = swordPrototype.copy();
        Item armorCopy = armorPrototype.copy();
        Item potionCopy = potionPrototype.copy();

        System.out.println(
                "Прототип і копія меча — різні об'єкти: "
                        + (swordPrototype != swordCopy)
        );

        controller.addItem(character, swordCopy);
        controller.addItem(character, armorCopy);
        controller.addItem(character, potionCopy);
        controller.showInventory(character);

        character.takeDamage(40);
        controller.useItem(character, "Срібний меч");
        controller.useItem(character, "Обладунки відьмака");
        controller.useItem(character, "Ластівка");
        character.showInformation();

        controller.saveInventory(character);
        controller.showSavedInventory("Геральт");
    }
}
