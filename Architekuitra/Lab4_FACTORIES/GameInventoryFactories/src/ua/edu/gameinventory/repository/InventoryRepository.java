package ua.edu.gameinventory.repository;

/**
 * Об'єднує можливості читання та запису інвентарів.
 *
 * Конкретне сховище може реалізувати цей інтерфейс,
 * водночас клієнти системи можуть залежати окремо
 * від InventoryReader або InventoryWriter.
 */
public interface InventoryRepository
        extends InventoryReader, InventoryWriter {
}