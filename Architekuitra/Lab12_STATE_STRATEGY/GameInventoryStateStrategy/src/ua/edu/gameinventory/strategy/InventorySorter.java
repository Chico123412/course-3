package ua.edu.gameinventory.strategy;
import java.util.List;
import java.util.Objects;
import ua.edu.gameinventory.model.Item;
/** Контекст Strategy, що дозволяє змінювати алгоритм під час виконання. */
public class InventorySorter {
    /** Обраний алгоритм сортування. */
    private ItemSortStrategy strategy;
    /** @param strategy початкова стратегія */
    public InventorySorter(ItemSortStrategy strategy) {
        setStrategy(strategy);
    }
    /** @param strategy нова стратегія */
    public void setStrategy(ItemSortStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }
    /** @param items предмети
     * @return результат обраного алгоритму */
    public List<Item> sort(List<Item> items) {
        return strategy.sort(items);
    }
}
