package ua.edu.gameinventory;

import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.decorator.EnchantedItemDecorator;
import ua.edu.gameinventory.decorator.LightweightItemDecorator;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.proxy.InventoryAccess;
import ua.edu.gameinventory.proxy.InventoryAccessProxy;
import ua.edu.gameinventory.proxy.RealInventoryAccess;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.service.InventoryService;

/** Демонструє Decorator та Proxy у системі інвентарю. */
public class Main {
    /** Забороняє створення екземплярів службового класу. */
    private Main() {
    }

    /** @param args аргументи командного рядка */
    public static void main(String[] args) {
        InventoryRepository repository = new InMemoryInventoryRepository();
        InventoryService service = new InventoryService(repository, repository);
        InventoryController controller = new InventoryController(service);
        GameCharacter character = new GameCharacter("Геральт", 10);

        System.out.println("=== ЛАБОРАТОРНА №8 ===");
        demonstrateDecorator(controller, character);
        demonstrateProxy(controller, character);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Демонструє послідовне розширення предмета обгортками.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     */
    private static void demonstrateDecorator(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- DECORATOR ---");
        Item sword = new Weapon(
                "Срібний меч", 3.5, "Меч проти чудовиськ", 45);
        Item enchantedSword = new EnchantedItemDecorator(sword, 20);
        Item improvedSword = new LightweightItemDecorator(
                enchantedSword, 0.7);

        System.out.println("Початкова вага: " + sword.getWeight());
        System.out.println("Вага після декорування: "
                + improvedSword.getWeight());
        System.out.println("Опис: " + improvedSword.getDescription());
        controller.addItem(character, improvedSword);
        controller.useItem(character, improvedSword.getName());
    }

    /**
     * Демонструє контроль доступу до інвентарю.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     */
    private static void demonstrateProxy(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- PROXY ---");
        InventoryAccess realAccess = new RealInventoryAccess(controller);
        InventoryAccess guestAccess = new InventoryAccessProxy(
                realAccess, false);
        InventoryAccess administratorAccess = new InventoryAccessProxy(
                realAccess, true);

        guestAccess.showInventory(character);
        guestAccess.removeItem(character, "Срібний меч");
        administratorAccess.removeItem(character, "Срібний меч");
        administratorAccess.showInventory(character);
    }
}
