package ua.edu.gameinventory.state;
import java.util.Objects;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
/** Контекст State, який делегує операції поточному об'єкту стану. */
public class StatefulInventory {
    /** Інвентар предметної області. */
    private final Inventory inventory;
    /** Поточний стан. */
    private InventoryState state;
    /** @param capacity місткість інвентарю */
    public StatefulInventory(int capacity) {
        inventory = new Inventory(capacity);
        state = new OpenInventoryState();
    }
    /** @param state новий стан */
    public void setState(InventoryState state) {
        this.state = Objects.requireNonNull(state);
        System.out.println("State: поточний стан — " + state.getName());
    }
    /** @param item предмет
     * @return результат додавання */
    public boolean add(Item item) { return state.add(this, item); }
    /** @param name назва
     * @return видалений предмет або null */
    public Item remove(String name) { return state.remove(this, name); }
    /** @return інвентар */
    public Inventory getInventory() { return inventory; }
    /** @return назва поточного стану */
    public String getStateName() { return state.getName(); }
}
