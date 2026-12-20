package ua.edu.gameinventory;
import ua.edu.gameinventory.model.*;
import ua.edu.gameinventory.template.*;
import ua.edu.gameinventory.visitor.*;
/** Демонструє Template Method та Visitor для інвентарю персонажа. */
public class Main {
    /** Забороняє створення службового об'єкта. */
    private Main() { }
    /** Запускає демонстрацію.
     * @param args аргументи командного рядка */
    public static void main(String[] args) {
        GameCharacter character = new GameCharacter("Геральт", 5);
        Inventory inventory = character.getInventory();
        inventory.addItem(new Weapon("Срібний меч", 3.5, "Зброя героя", 45));
        inventory.addItem(new Armor("Сталевий нагрудник", 7.0, "Захист героя", 30));
        inventory.addItem(new Consumable("Лікувальне зілля", 0.3, "Лікування", 25));
        System.out.println("\n=== ЛАБОРАТОРНА №13 ===");
        demonstrateTemplate(inventory);
        demonstrateVisitor(inventory);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }
    /** Демонструє шаблонний метод.
     * @param inventory інвентар для звіту */
    private static void demonstrateTemplate(Inventory inventory) {
        System.out.println("\n--- TEMPLATE METHOD ---");
        InventoryReport compact = new CompactInventoryReport();
        InventoryReport detailed = new DetailedInventoryReport();
        compact.generate(inventory);
        detailed.generate(inventory);
    }
    /** Демонструє відвідувачів.
     * @param inventory інвентар для відвідування */
    private static void demonstrateVisitor(Inventory inventory) {
        System.out.println("\n--- VISITOR ---");
        ItemVisitor description = new DescriptionVisitor();
        ValueVisitor value = new ValueVisitor();
        for (Item item : inventory.getItems()) {
            item.accept(description);
            item.accept(value);
        }
        System.out.println("Загальна умовна вартість: " + value.getTotal());
        if (value.getTotal() != 740) {
            throw new IllegalStateException("Некоректний результат Visitor");
        }
        value.reset();
        if (value.getTotal() != 0) {
            throw new IllegalStateException("Результат не обнулено");
        }
    }
}
