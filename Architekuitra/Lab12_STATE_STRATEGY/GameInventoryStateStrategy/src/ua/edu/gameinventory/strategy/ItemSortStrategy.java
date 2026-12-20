package ua.edu.gameinventory.strategy;
import java.util.List;
import ua.edu.gameinventory.model.Item;
/** Описує взаємозамінний алгоритм сортування предметів. */
public interface ItemSortStrategy {
    /** @param items предмети
     * @return відсортована копія списку */
    List<Item> sort(List<Item> items);
}
