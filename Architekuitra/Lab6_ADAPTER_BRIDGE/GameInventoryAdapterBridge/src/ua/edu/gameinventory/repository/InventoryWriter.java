package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

/**
 * Визначає операцію збереження інвентарів.
 *
 * Клієнти, яким потрібен лише запис, залежать
 * тільки від цього невеликого інтерфейсу.
 * Це відповідає Interface Segregation Principle.
 */
public interface InventoryWriter {

    /**
     * Зберігає інвентар персонажа.
     *
     * @param characterName ім'я персонажа
     * @param inventory інвентар персонажа
     */
    void save(String characterName, Inventory inventory);
}