package ua.edu.gameinventory;

import ua.edu.gameinventory.abstractfactory.EquipmentFactory;
import ua.edu.gameinventory.abstractfactory.EquipmentSet;
import ua.edu.gameinventory.abstractfactory.MageEquipmentFactory;
import ua.edu.gameinventory.abstractfactory.WarriorEquipmentFactory;
import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.factorymethod.ConsumableCreator;
import ua.edu.gameinventory.factorymethod.ItemCreator;
import ua.edu.gameinventory.factorymethod.WeaponCreator;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.repository.InMemoryInventoryRepository;
import ua.edu.gameinventory.repository.InventoryRepository;
import ua.edu.gameinventory.service.InventoryService;

/**
 * Демонструє Factory Method та Abstract Factory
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
        GameCharacter character =
                new GameCharacter("Геральт", 8);

        System.out.println("=== ЛАБОРАТОРНА №4 ===");
        demonstrateFactoryMethod(controller, character);
        demonstrateAbstractFactory(controller, character);

        controller.showInventory(character);
        controller.useItem(character, "Сталевий меч");
        controller.useItem(character, "Латні обладунки");
        character.showInformation();

        controller.saveInventory(character);
        controller.showSavedInventory("Геральт");
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Демонструє створення предметів конкретними творцями.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     */
    private static void demonstrateFactoryMethod(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- FACTORY METHOD ---");

        ItemCreator weaponCreator = new WeaponCreator(
                "Срібний меч", 3.5,
                "Меч для боротьби з чудовиськами", 45
        );
        ItemCreator potionCreator = new ConsumableCreator(
                "Ластівка", 0.5,
                "Лікувальне зілля", 25
        );

        Item weapon = weaponCreator.createItem();
        Item potion = potionCreator.createItem();

        controller.addItem(character, weapon);
        controller.addItem(character, potion);
    }

    /**
     * Демонструє створення сімейства пов'язаних предметів.
     *
     * @param controller контролер інвентарю
     * @param character персонаж
     */
    private static void demonstrateAbstractFactory(
            InventoryController controller,
            GameCharacter character
    ) {
        System.out.println("\n--- ABSTRACT FACTORY ---");

        EquipmentFactory warriorFactory =
                new WarriorEquipmentFactory();
        EquipmentSet warriorSet =
                new EquipmentSet(warriorFactory);

        controller.addItem(character, warriorSet.getWeapon());
        controller.addItem(character, warriorSet.getArmor());
        controller.addItem(character, warriorSet.getConsumable());

        EquipmentFactory mageFactory =
                new MageEquipmentFactory();
        EquipmentSet mageSet = new EquipmentSet(mageFactory);

        System.out.println(
                "Інша фабрика створила комплект: "
                        + mageSet.getWeapon().getName() + ", "
                        + mageSet.getArmor().getName() + ", "
                        + mageSet.getConsumable().getName()
        );
    }
}
