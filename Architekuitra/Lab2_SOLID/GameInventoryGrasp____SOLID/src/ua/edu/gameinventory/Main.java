package ua.edu.gameinventory;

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

/**
 * Запускає демонстрацію застосування
 * принципів SOLID у системі інвентарю.
 */
public class Main {

    /**
     * Забороняє створення екземплярів службового класу.
     */
    private Main() {
    }

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        InventoryRepository repository =
                new InMemoryInventoryRepository();

        InventoryReader reader = repository;
        InventoryWriter writer = repository;

        InventoryService service =
                new InventoryService(reader, writer);

        InventoryController controller =
                new InventoryController(service);

        GameCharacter character =
                new GameCharacter("Геральт", 4);

        Item sword = new Weapon(
                "Срібний меч",
                3.5,
                "Меч для боротьби з чудовиськами",
                45
        );

        Item armor = new Armor(
                "Обладунки відьмака",
                7.2,
                "Легкі захисні обладунки",
                30
        );

        Item potion = new Consumable(
                "Ластівка",
                0.5,
                "Лікувальне зілля",
                25
        );

        Item secondWeapon = new Weapon(
                "Сталевий меч",
                4.0,
                "Меч для боротьби з людьми",
                35
        );

        Item extraItem = new Consumable(
                "Їжа",
                0.3,
                "Відновлює сили персонажа",
                10
        );

        System.out.println(
                "=== ДЕМОНСТРАЦІЯ ПРИНЦИПІВ SOLID ==="
        );

        controller.addItem(character, sword);
        controller.addItem(character, armor);
        controller.addItem(character, potion);
        controller.addItem(character, secondWeapon);

        controller.addItem(character, extraItem);

        controller.showInventory(character);

        character.takeDamage(35);

        controller.useItem(character, "Срібний меч");
        controller.useItem(
                character,
                "Обладунки відьмака"
        );
        controller.useItem(character, "Ластівка");

        character.showInformation();

        controller.removeItem(
                character,
                "Сталевий меч"
        );

        controller.saveInventory(character);
        controller.showSavedInventory("Геральт");

        System.out.println(
                "\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ==="
        );
    }
}