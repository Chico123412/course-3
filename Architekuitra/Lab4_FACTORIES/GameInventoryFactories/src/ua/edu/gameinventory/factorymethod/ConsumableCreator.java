package ua.edu.gameinventory.factorymethod;

import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Item;

/** Конкретний творець витратних предметів. */
public class ConsumableCreator extends ItemCreator {

    /** Назва предмета. */
    private final String name;
    /** Вага предмета. */
    private final double weight;
    /** Опис предмета. */
    private final String description;
    /** Кількість відновленого здоров'я. */
    private final int healthRestore;

    /**
     * Створює фабрику витратного предмета.
     *
     * @param name назва
     * @param weight вага
     * @param description опис
     * @param healthRestore відновлення здоров'я
     */
    public ConsumableCreator(
            String name,
            double weight,
            String description,
            int healthRestore
    ) {
        this.name = name;
        this.weight = weight;
        this.description = description;
        this.healthRestore = healthRestore;
    }

    /**
     * Створює витратний предмет.
     *
     * @return новий об'єкт Consumable
     */
    @Override
    public Item createItem() {
        return new Consumable(
                name, weight, description, healthRestore
        );
    }
}
