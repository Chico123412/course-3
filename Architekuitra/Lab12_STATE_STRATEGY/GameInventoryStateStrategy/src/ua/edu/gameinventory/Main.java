package ua.edu.gameinventory;
import java.util.List;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.state.StatefulInventory;
import ua.edu.gameinventory.strategy.InventorySorter;
import ua.edu.gameinventory.strategy.NameSortStrategy;
import ua.edu.gameinventory.strategy.WeightSortStrategy;
/** Демонструє State і Strategy у системі інвентарю персонажа. */
public class Main {
    /** Забороняє створення службового об'єкта. */
    private Main() { }
    /** @param args аргументи командного рядка */
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНА №12 ===");
        Item sword = new Weapon("Срібний меч", 3.5, "Зброя героя", 45);
        Item armor = new Armor("Броня", 7.0, "Захист героя", 30);
        Item potion = new Consumable("Лікувальне зілля", 0.3, "Лікування", 25);
        demonstrateState(sword, armor, potion);
        demonstrateStrategy(List.of(sword, armor, potion));
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }
    /** @param sword меч
     * @param armor броня
     * @param potion зілля */
    private static void demonstrateState(Item sword, Item armor, Item potion) {
        System.out.println("\n--- STATE ---");
        StatefulInventory inventory = new StatefulInventory(2);
        System.out.println("Початковий стан: " + inventory.getStateName());
        inventory.add(sword);
        inventory.add(armor);
        boolean rejected = !inventory.add(potion);
        if (!rejected) { throw new IllegalStateException("Повний інвентар прийняв предмет"); }
        inventory.remove(sword.getName());
        if (!inventory.add(potion)) {
            throw new IllegalStateException("Відкритий інвентар не прийняв предмет");
        }
        inventory.getInventory().showItems();
    }
    /** @param items предмети для сортування */
    private static void demonstrateStrategy(List<Item> items) {
        System.out.println("\n--- STRATEGY ---");
        InventorySorter sorter = new InventorySorter(new NameSortStrategy());
        System.out.println("Сортування за назвою:");
        show(sorter.sort(items));
        sorter.setStrategy(new WeightSortStrategy());
        System.out.println("Сортування за вагою:");
        List<Item> sorted = sorter.sort(items);
        show(sorted);
        if (sorted.get(0).getWeight() != 0.3) {
            throw new IllegalStateException("Некоректне сортування");
        }
    }
    /** @param items предмети для виведення */
    private static void show(List<Item> items) {
        for (Item item : items) {
            System.out.println(item.getName() + ", вага: " + item.getWeight());
        }
    }
}
