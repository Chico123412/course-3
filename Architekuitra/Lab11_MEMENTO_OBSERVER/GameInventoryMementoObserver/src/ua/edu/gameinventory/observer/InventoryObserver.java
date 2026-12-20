package ua.edu.gameinventory.observer;

import ua.edu.gameinventory.model.Item;

/**
 * Визначає реакцію підписника на зміну інвентарю.
 */
public interface InventoryObserver {

    /**
     * Отримує повідомлення про зміну.
     *
     * @param event опис події
     * @param item змінений предмет
     * @param itemCount поточна кількість предметів
     * @param totalWeight поточна загальна вага
     */
    void update(
            String event,
            Item item,
            int itemCount,
            double totalWeight
    );
}
