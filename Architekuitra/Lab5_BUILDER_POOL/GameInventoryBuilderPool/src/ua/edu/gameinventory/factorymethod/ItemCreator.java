package ua.edu.gameinventory.factorymethod;

import ua.edu.gameinventory.model.Item;

/**
 * Оголошує фабричний метод створення предмета.
 * Конкретні творці визначають, який саме предмет буде створено.
 */
public abstract class ItemCreator {

    /**
     * Створює предмет гри.
     *
     * @return новий предмет
     */
    public abstract Item createItem();
}
