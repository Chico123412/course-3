package ua.edu.gameinventory.abstractfactory;

import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Weapon;

/** Створює узгоджений комплект спорядження мага. */
public class MageEquipmentFactory implements EquipmentFactory {

    /** {@inheritDoc} */
    @Override
    public Weapon createWeapon() {
        return new Weapon(
                "Магічний посох", 2.5,
                "Зброя для створення заклять", 55
        );
    }

    /** {@inheritDoc} */
    @Override
    public Armor createArmor() {
        return new Armor(
                "Мантія мага", 1.5,
                "Легка магічна броня", 20
        );
    }

    /** {@inheritDoc} */
    @Override
    public Consumable createConsumable() {
        return new Consumable(
                "Магічний еліксир", 0.3,
                "Відновлює здоров'я мага", 25
        );
    }
}
