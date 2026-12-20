package ua.edu.gameinventory.state;
import ua.edu.gameinventory.model.Item;
/** Забороняє додавання до повного інвентарю та відкриває його після видалення. */
public class FullInventoryState implements InventoryState {
    /** @param context контекст
     * @param item предмет
     * @return false, оскільки місця немає */
    @Override
    public boolean add(StatefulInventory context, Item item) {
        System.out.println("State: додавання заборонено, інвентар повний");
        return false;
    }
    /** @param context контекст
     * @param name назва
     * @return видалений предмет або null */
    @Override
    public Item remove(StatefulInventory context, String name) {
        Item removed = context.getInventory().removeItem(name);
        if (!context.getInventory().isFull()) {
            context.setState(new OpenInventoryState());
        }
        return removed;
    }
    /** @return назва стану */
    @Override
    public String getName() { return "Заповнений"; }
}
