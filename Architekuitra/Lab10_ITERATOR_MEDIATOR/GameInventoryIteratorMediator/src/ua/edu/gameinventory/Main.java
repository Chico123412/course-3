package ua.edu.gameinventory;

import ua.edu.gameinventory.iterator.InventoryCollection;
import ua.edu.gameinventory.iterator.ItemIterator;
import ua.edu.gameinventory.mediator.CharacterComponent;
import ua.edu.gameinventory.mediator.InventoryComponent;
import ua.edu.gameinventory.mediator.InventoryMediator;
import ua.edu.gameinventory.mediator.MessageComponent;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;

/**
 * Демонструє Iterator та Mediator у системі інвентарю.
 */
public class Main {

    /** Забороняє створення екземплярів службового класу. */
    private Main() {
    }

    /**
     * Запускає демонстрацію поведінкових шаблонів.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        GameCharacter character = new GameCharacter("Геральт", 10);
        character.getInventory().addItem(new Weapon(
                "Срібний меч", 3.5, "Меч проти чудовиськ", 45));
        character.getInventory().addItem(new Armor(
                "Сталевий нагрудник", 7.0, "Міцний захист", 30));

        System.out.println("=== ЛАБОРАТОРНА №10 ===");
        demonstrateIterator(character);
        demonstrateMediator(character);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Демонструє обхід предметів через окремий ітератор.
     *
     * @param character персонаж
     */
    private static void demonstrateIterator(GameCharacter character) {
        System.out.println("\n--- ITERATOR ---");
        InventoryCollection collection = new InventoryCollection(
                character.getInventory()
        );
        ItemIterator iterator = collection.createIterator();

        while (iterator.hasNext()) {
            Item item = iterator.next();
            System.out.println("Ітератор знайшов: " + item.getName());
        }

        iterator.reset();
        System.out.println("Після reset перший предмет: "
                + iterator.next().getName());
    }

    /**
     * Демонструє взаємодію компонентів через посередника.
     *
     * @param character персонаж
     */
    private static void demonstrateMediator(GameCharacter character) {
        System.out.println("\n--- MEDIATOR ---");
        CharacterComponent characterComponent =
                new CharacterComponent(character);
        InventoryComponent inventoryComponent =
                new InventoryComponent(character.getInventory());
        MessageComponent messageComponent = new MessageComponent();
        new InventoryMediator(
                characterComponent,
                inventoryComponent,
                messageComponent
        );

        Item potion = new Consumable(
                "Лікувальне зілля",
                0.3,
                "Відновлює здоров'я",
                30
        );
        character.takeDamage(40);
        characterComponent.pickUp(potion);
        characterComponent.showInventory();
        characterComponent.use(potion);
        characterComponent.showInventory();
    }
}
