package ua.edu.gameinventory;

import ua.edu.gameinventory.composite.ItemGroup;
import ua.edu.gameinventory.composite.ItemLeaf;
import ua.edu.gameinventory.flyweight.InventoryEntry;
import ua.edu.gameinventory.flyweight.ItemType;
import ua.edu.gameinventory.flyweight.ItemTypeFactory;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Weapon;

/** Демонструє Composite та Flyweight у системі інвентарю. */
public class Main {
    /** Забороняє створення екземплярів службового класу. */
    private Main() {
    }

    /** @param args аргументи командного рядка */
    public static void main(String[] args) {
        System.out.println("=== ЛАБОРАТОРНА №7 ===");
        demonstrateComposite();
        demonstrateFlyweight();
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /** Демонструє деревоподібну структуру предметів. */
    private static void demonstrateComposite() {
        System.out.println("\n--- COMPOSITE ---");
        ItemGroup inventory = new ItemGroup("Інвентар героя");
        ItemGroup equipment = new ItemGroup("Спорядження");
        ItemGroup supplies = new ItemGroup("Припаси");
        equipment.add(new ItemLeaf(new Weapon(
                "Срібний меч", 3.5, "Меч проти чудовиськ", 45)));
        equipment.add(new ItemLeaf(new Armor(
                "Сталевий нагрудник", 7.0, "Міцний захист", 30)));
        supplies.add(new ItemLeaf(new Consumable(
                "Лікувальне зілля", 0.3, "Відновлює здоров'я", 25)));
        inventory.add(equipment);
        inventory.add(supplies);
        inventory.show("");
    }

    /** Демонструє повторне використання спільних даних. */
    private static void demonstrateFlyweight() {
        System.out.println("\n--- FLYWEIGHT ---");
        ItemTypeFactory factory = new ItemTypeFactory();
        ItemType potionType = factory.getType(
                "Лікувальне зілля", "Відновлює здоров'я", "potion.png");
        ItemType samePotionType = factory.getType(
                "Лікувальне зілля", "Відновлює здоров'я", "potion.png");
        new InventoryEntry(101, 3, potionType).show();
        new InventoryEntry(102, 8, samePotionType).show();
        System.out.println("Об'єкти використовують один тип: "
                + (potionType == samePotionType));
        System.out.println("Створено типів у кеші: "
                + factory.getCreatedTypeCount());
    }
}
