package ua.edu.gameinventory;

import ua.edu.gameinventory.memento.InventoryHistory;
import ua.edu.gameinventory.memento.InventoryOriginator;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.observer.ConsoleInventoryObserver;
import ua.edu.gameinventory.observer.ObservableInventory;
import ua.edu.gameinventory.observer.WeightInventoryObserver;

/**
 * Демонструє Memento та Observer у системі інвентарю.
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
        Inventory inventory = character.getInventory();
        Item sword = new Weapon(
                "Срібний меч", 3.5, "Меч проти чудовиськ", 45);
        Item armor = new Armor(
                "Сталевий нагрудник", 7.0, "Міцний захист", 30);
        inventory.addItem(sword);
        inventory.addItem(armor);

        System.out.println("=== ЛАБОРАТОРНА №11 ===");
        demonstrateMemento(inventory);
        demonstrateObserver(inventory);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Демонструє збереження, зміну та відновлення стану.
     *
     * @param inventory інвентар
     */
    private static void demonstrateMemento(Inventory inventory) {
        System.out.println("\n--- MEMENTO ---");
        InventoryOriginator originator = new InventoryOriginator(inventory);
        InventoryHistory history = new InventoryHistory();
        history.save(originator);

        inventory.removeItem("Срібний меч");
        inventory.addItem(new Consumable(
                "Лікувальне зілля",
                0.3,
                "Відновлює здоров'я",
                30
        ));
        System.out.println("Стан після змін:");
        inventory.showItems();

        history.restoreLast(originator);
        System.out.println("Стан після відновлення:");
        inventory.showItems();
    }

    /**
     * Демонструє автоматичні повідомлення підписників.
     *
     * @param inventory інвентар
     */
    private static void demonstrateObserver(Inventory inventory) {
        System.out.println("\n--- OBSERVER ---");
        ObservableInventory observable = new ObservableInventory(inventory);
        observable.subscribe(new ConsoleInventoryObserver());
        observable.subscribe(new WeightInventoryObserver());

        observable.addItem(new Consumable(
                "Еліксир сили",
                0.5,
                "Тимчасово підсилює персонажа",
                10
        ));
        observable.removeItem("Сталевий нагрудник");
        inventory.showItems();
    }
}
