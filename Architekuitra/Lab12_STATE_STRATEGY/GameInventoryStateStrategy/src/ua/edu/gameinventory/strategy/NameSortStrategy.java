package ua.edu.gameinventory.strategy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ua.edu.gameinventory.model.Item;
/** Сортує предмети за назвою без зміни початкового списку. */
public class NameSortStrategy implements ItemSortStrategy {
    /** @param items предмети
     * @return копія, відсортована за назвою */
    @Override
    public List<Item> sort(List<Item> items) {
        List<Item> result = new ArrayList<>(items);
        result.sort(Comparator.comparing(Item::getName));
        return result;
    }
}
