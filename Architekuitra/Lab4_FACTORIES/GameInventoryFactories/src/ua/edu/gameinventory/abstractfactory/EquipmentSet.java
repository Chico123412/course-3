package ua.edu.gameinventory.abstractfactory;

import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Weapon;

/**
 * Клієнт абстрактної фабрики, який отримує повний
 * узгоджений комплект спорядження.
 */
public class EquipmentSet {

    /** Зброя комплекту. */
    private final Weapon weapon;
    /** Броня комплекту. */
    private final Armor armor;
    /** Витратний предмет комплекту. */
    private final Consumable consumable;

    /**
     * Створює комплект за допомогою переданої фабрики.
     *
     * @param factory фабрика сімейства спорядження
     */
    public EquipmentSet(EquipmentFactory factory) {
        weapon = factory.createWeapon();
        armor = factory.createArmor();
        consumable = factory.createConsumable();
    }

    /** @return зброя комплекту */
    public Weapon getWeapon() {
        return weapon;
    }

    /** @return броня комплекту */
    public Armor getArmor() {
        return armor;
    }

    /** @return витратний предмет комплекту */
    public Consumable getConsumable() {
        return consumable;
    }
}
