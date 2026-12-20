package ua.edu.gameinventory.observer;

import ua.edu.gameinventory.model.Item;

/**
 * Стежить за зміною загальної ваги інвентарю.
 */
public class WeightInventoryObserver implements InventoryObserver {

    /**
     * Виводить актуальну вагу після події.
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
                "Спостерігач ваги: після зміни вага = " + totalWeight
        );
    }
}
