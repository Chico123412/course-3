package ua.edu.gameinventory.abstractfactory;

import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Weapon;

/** Створює узгоджений комплект спорядження воїна. */
public class WarriorEquipmentFactory implements EquipmentFactory {

    /** {@inheritDoc} */
    @Override
    public Weapon createWeapon() {
        return new Weapon(
                "Дворучний меч", 6.0,
                "Важка зброя воїна", 60
        );
    }

    /** {@inheritDoc} */
    @Override
    public Armor createArmor() {
        return new Armor(
                "Латні обладунки", 12.0,
                "Міцна броня воїна", 50
        );
    }

    /** {@inheritDoc} */
    @Override
    public Consumable createConsumable() {
        return new Consumable(
                "Еліксир сили", 0.4,
                "Відновлює сили воїна", 30
        );
    }
}
