package ua.edu.gameinventory.state;
import ua.edu.gameinventory.model.Item;
/** Дозволяє зміну відкритого інвентарю та переводить його у заповнений стан. */
public class OpenInventoryState implements InventoryState {
    /** @param context контекст
     * @param item предмет
     * @return результат додавання */
    @Override
    public boolean add(StatefulInventory context, Item item) {
        boolean added = context.getInventory().addItem(item);
        if (context.getInventory().isFull()) {
            context.setState(new FullInventoryState());
        }
        return added;
    }
    /** @param context контекст
     * @param name назва
     * @return видалений предмет або null */
    @Override
    public Item remove(StatefulInventory context, String name) {
        return context.getInventory().removeItem(name);
    }
    /** @return назва стану */
    @Override
    public String getName() { return "Відкритий"; }
}
