package ua.edu.gameinventory.strategy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ua.edu.gameinventory.model.Item;
/** Сортує предмети за зростанням ваги. */
public class WeightSortStrategy implements ItemSortStrategy {
    /** @param items предмети
     * @return копія, відсортована за вагою */
    @Override
    public List<Item> sort(List<Item> items) {
        List<Item> result = new ArrayList<>(items);
        result.sort(Comparator.comparingDouble(Item::getWeight));
        return result;
    }
}
