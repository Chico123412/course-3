package ua.edu.gameinventory;

import ua.edu.gameinventory.adapter.LegacyGameItem;
import ua.edu.gameinventory.adapter.LegacyItemAdapter;
import ua.edu.gameinventory.bridge.CompactItemView;
import ua.edu.gameinventory.bridge.ConsoleItemRenderer;
import ua.edu.gameinventory.bridge.DetailedItemView;
import ua.edu.gameinventory.bridge.FramedItemRenderer;
import ua.edu.gameinventory.bridge.ItemView;
import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.service.InventoryService;

/**
 * Демонструє Adapter та Bridge у системі інвентарю.
 */
public class Main {

    /** Забороняє створення екземплярів службового класу. */
    private Main() {
    }

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        InventoryRepository repository = new InMemoryInventoryRepository();
        InventoryService service = new InventoryService(repository, repository);
        InventoryController controller = new InventoryController(service);
        GameCharacter character = new GameCharacter("Геральт", 5);

        System.out.println("=== ЛАБОРАТОРНА №6 ===");
        Item adaptedItem = demonstrateAdapter(controller, character);
        demonstrateBridge(adaptedItem);
        controller.showInventory(character);
        controller.useItem(character, adaptedItem.getName());
        controller.saveInventory(character);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Демонструє підключення предмета старого формату.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     * @return адаптований предмет
     */
    private static Item demonstrateAdapter(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- ADAPTER ---");
        LegacyGameItem legacyItem = new LegacyGameItem(
                "Стародавній амулет",
                0.8,
                "Предмет зі старої версії гри",
                70
        );
        Item adaptedItem = new LegacyItemAdapter(legacyItem);
        controller.addItem(character, adaptedItem);
        return adaptedItem;
    }

    /**
     * Демонструє незалежну зміну представлення та виведення.
     *
     * @param adaptedItem предмет для показу
     */
    private static void demonstrateBridge(Item adaptedItem) {
        System.out.println("\n--- BRIDGE ---");
        Item normalItem = new Weapon(
                "Срібний меч",
                3.5,
                "Меч для боротьби з чудовиськами",
                45
        );
        ItemView compactView = new CompactItemView(new ConsoleItemRenderer());
        ItemView detailedView = new DetailedItemView(new FramedItemRenderer());
        compactView.show(normalItem);
        detailedView.show(adaptedItem);
    }
}
