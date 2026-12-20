package ua.edu.gameinventory.state;
import ua.edu.gameinventory.model.Item;
/** Визначає поведінку інвентарю залежно від поточного стану. */
public interface InventoryState {
    /** @param context контекст інвентарю
     * @param item предмет
     * @return результат додавання */
    boolean add(StatefulInventory context, Item item);
    /** @param context контекст інвентарю
     * @param name назва предмета
     * @return видалений предмет або null */
    Item remove(StatefulInventory context, String name);
    /** @return назва стану */
    String getName();
}
