package ua.edu.gameinventory.observer;

import ua.edu.gameinventory.model.Item;

/**
 * Виводить загальне повідомлення про зміну інвентарю.
 */
public class ConsoleInventoryObserver implements InventoryObserver {

    /**
     * Виводить подію та кількість предметів.
     *
     * @param event опис події
     * @param item змінений предмет
     * @param itemCount поточна кількість предметів
     * @param totalWeight поточна загальна вага
     */
    @Override
    public void update(
            String event,
            Item item,
            int itemCount,
            double totalWeight
    ) {
        System.out.println(
                "Спостерігач журналу: " + event + " \""
                        + item.getName() + "\", предметів: " + itemCount
        );
    }
}
