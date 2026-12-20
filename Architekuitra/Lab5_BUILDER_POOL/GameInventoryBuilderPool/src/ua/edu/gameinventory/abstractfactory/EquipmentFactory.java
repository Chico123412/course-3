package ua.edu.gameinventory.abstractfactory;

import ua.edu.gameinventory.model.Armor;
import ua.edu.gameinventory.model.Consumable;
import ua.edu.gameinventory.model.Weapon;

/**
 * Абстрактна фабрика для створення пов'язаного комплекту
 * зброї, броні та витратного предмета.
 */
public interface EquipmentFactory {

    /** @return зброя з комплекту */
    Weapon createWeapon();

    /** @return броня з комплекту */
    Armor createArmor();

    /** @return витратний предмет з комплекту */
    Consumable createConsumable();
}
