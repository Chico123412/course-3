package ua.edu.gameinventory.observer;

import java.util.ArrayList;
import java.util.List;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;

/**
 * Керує інвентарем і сповіщає підписників про успішні зміни.
 */
public class ObservableInventory {

    /** Інвентар, за яким ведеться спостереження. */
    private final Inventory inventory;

    /** Зареєстровані спостерігачі. */
    private final List<InventoryObserver> observers = new ArrayList<>();

    /**
     * Створює спостережуваний інвентар.
     *
     * @param inventory інвентар
     */
    public ObservableInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Додає спостерігача.
     *
     * @param observer спостерігач
     */
    public void subscribe(InventoryObserver observer) {
        observers.add(observer);
    }

    /**
     * Видаляє спостерігача.
     *
     * @param observer спостерігач
     */
    public void unsubscribe(InventoryObserver observer) {
        observers.remove(observer);
    }

    /**
     * Додає предмет і повідомляє підписників.
     *
     * @param item предмет
     */
    public void addItem(Item item) {
        if (inventory.addItem(item)) {
            notifyObservers("додано", item);
        }
    }

    /**
     * Видаляє предмет і повідомляє підписників.
     *
     * @param itemName назва предмета
     */
    public void removeItem(String itemName) {
        Item removedItem = inventory.removeItem(itemName);
        if (removedItem != null) {
            notifyObservers("видалено", removedItem);
        }
    }

    /**
     * Відправляє однакове повідомлення всім підписникам.
     *
     * @param event опис події
     * @param item змінений предмет
     */
    private void notifyObservers(String event, Item item) {
        for (InventoryObserver observer : observers) {
            observer.update(
                    event,
                    item,
                    inventory.getItemCount(),
                    inventory.getTotalWeight()
            );
        }
    }
}
