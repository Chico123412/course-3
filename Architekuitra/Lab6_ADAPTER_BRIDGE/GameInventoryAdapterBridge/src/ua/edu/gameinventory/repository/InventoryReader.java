package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

/**
 * Визначає операцію читання збережених інвентарів.
 *
 * Клієнти, яким потрібне лише читання, залежать
 * тільки від цього невеликого інтерфейсу.
 * Це відповідає Interface Segregation Principle.
 */
public interface InventoryReader {

    /**
     * Шукає інвентар за іменем персонажа.
     *
     * @param characterName ім'я персонажа
     * @return знайдений інвентар або {@code null},
     *         якщо дані відсутні
     */
    Inventory findByCharacterName(String characterName);
}