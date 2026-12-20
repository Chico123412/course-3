package ua.edu.gameinventory;

import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.service.InventoryService;

/**
 * Головний клас програми для демонстрації
 * системи інвентарю ігрового персонажа.
 *
 * Створює необхідні об'єкти системи та запускає
 * демонстраційний сценарій застосування принципів GRASP.
 */
public class Main {

    /**
     * Закритий конструктор забороняє створення
     * екземплярів головного службового класу.
     */
    private Main() {
    }

    /**
     * Точка входу в програму.
     *
     * Створює персонажа та предмети, демонструє
     * додавання, використання, видалення і збереження
     * предметів інвентарю.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        InventoryRepository repository =
                new InMemoryInventoryRepository();

        InventoryService service =
                new InventoryService(repository);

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
                "=== СИСТЕМА ІНВЕНТАРЮ ПЕРСОНАЖА ==="
        );

        controller.addItem(character, sword);
        controller.addItem(character, armor);
        controller.addItem(character, potion);
        controller.addItem(character, secondWeapon);

        controller.addItem(character, extraItem);

        controller.showInventory(character);

        character.takeDamage(35);

        controller.useItem(character, "Срібний меч");
        controller.useItem(character, "Обладунки відьмака");
        controller.useItem(character, "Ластівка");

        controller.showInventory(character);

        controller.removeItem(character, "Сталевий меч");

        controller.showInventory(character);

        controller.saveInventory(character);
        controller.showSavedInventory("Геральт");

        System.out.println(
                "\n=== РОБОТУ ПРОГРАМИ ЗАВЕРШЕНО ==="
        );
    }
}