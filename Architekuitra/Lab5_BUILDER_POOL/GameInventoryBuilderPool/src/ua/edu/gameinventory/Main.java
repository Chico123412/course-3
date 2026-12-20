package ua.edu.gameinventory;

import ua.edu.gameinventory.builder.GameCharacterBuilder;
import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;
import ua.edu.gameinventory.objectpool.ItemPool;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.service.InventoryService;

/**
 * Демонструє Builder та Object Pool
 * у системі інвентарю персонажа.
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
        InventoryRepository repository =
                new InMemoryInventoryRepository();
        InventoryService service =
                new InventoryService(repository, repository);
        InventoryController controller =
                new InventoryController(service);

        System.out.println("=== ЛАБОРАТОРНА №5 ===");

        GameCharacter character = demonstrateBuilder();
        demonstrateObjectPool(controller, character);

        controller.showInventory(character);
        character.showInformation();
        controller.saveInventory(character);
        controller.showSavedInventory(character.getName());

        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Створює персонажа за допомогою будівельника.
     *
     * @return створений персонаж
     */
    private static GameCharacter demonstrateBuilder() {
        System.out.println("\n--- BUILDER ---");

        GameCharacter character = new GameCharacterBuilder()
                .setName("Геральт")
                .setInventoryCapacity(6)
                .addStartingItem(new Weapon(
                        "Срібний меч", 3.5,
                        "Меч для боротьби з чудовиськами", 45
                ))
                .addStartingItem(new Armor(
                        "Обладунки відьмака", 7.2,
                        "Легкі захисні обладунки", 30
                ))
                .build();

        System.out.println(
                "Створено персонажа: " + character.getName()
        );

        return character;
    }

    /**
     * Демонструє повторне використання предмета з пулу.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     */
    private static void demonstrateObjectPool(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- OBJECT POOL ---");

        ItemPool potionPool = new ItemPool(
                () -> new Consumable(
                        "Ластівка", 0.5,
                        "Лікувальне зілля", 25
                ),
                1
        );

        Item firstPotion = potionPool.acquire();
        controller.addItem(character, firstPotion);
        controller.removeItem(character, firstPotion.getName());
        potionPool.release(firstPotion);

        Item reusedPotion = potionPool.acquire();

        System.out.println(
                "Пул повторно видав той самий об'єкт: "
                        + (firstPotion == reusedPotion)
        );

        controller.addItem(character, reusedPotion);
        character.takeDamage(30);
        controller.useItem(character, reusedPotion.getName());
        potionPool.release(reusedPotion);

        System.out.println(
                "Доступно в пулі: "
                        + potionPool.getAvailableCount()
        );
        System.out.println(
                "Видано з пулу: "
                        + potionPool.getBorrowedCount()
        );
    }
}
