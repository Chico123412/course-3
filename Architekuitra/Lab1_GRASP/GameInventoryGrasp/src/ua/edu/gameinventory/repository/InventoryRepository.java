package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

/**
 * Визначає контракт для збереження та отримання інвентарів.
 *
 * Інтерфейс захищає систему від змін способу збереження даних.
 * Замість сховища в оперативній пам'яті можна додати реалізацію
 * для файла або бази даних без зміни основної логіки програми.
 *
 * Реалізує принцип GRASP Protected Variations.
 */
public interface InventoryRepository {

    /**
     * Зберігає інвентар персонажа.
     *
     * @param characterName ім'я персонажа
     * @param inventory інвентар персонажа
     */
    void save(String characterName, Inventory inventory);

    /**
     * Шукає збережений інвентар за іменем персонажа.
     *
     * @param characterName ім'я персонажа
     * @return знайдений інвентар або {@code null},
     *         якщо дані відсутні
     */
    Inventory findByCharacterName(String characterName);
}