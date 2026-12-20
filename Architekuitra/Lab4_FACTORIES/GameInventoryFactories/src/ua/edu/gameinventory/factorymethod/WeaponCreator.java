package ua.edu.gameinventory.factorymethod;

import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;

/** Конкретний творець зброї у шаблоні Factory Method. */
public class WeaponCreator extends ItemCreator {

    /** Назва зброї. */
    private final String name;
    /** Вага зброї. */
    private final double weight;
    /** Опис зброї. */
    private final String description;
    /** Показник шкоди. */
    private final int damage;

    /**
     * Створює фабрику зброї з потрібними характеристиками.
     *
     * @param name назва
     * @param weight вага
     * @param description опис
     * @param damage шкода
     */
    public WeaponCreator(
            String name,
            double weight,
            String description,
            int damage
    ) {
        this.name = name;
        this.weight = weight;
        this.description = description;
        this.damage = damage;
    }

    /**
     * Створює зброю.
     *
     * @return новий об'єкт Weapon
     */
    @Override
    public Item createItem() {
        return new Weapon(name, weight, description, damage);
    }
}
