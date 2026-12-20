package ua.edu.gameinventory.iterator;

import java.util.List;
import java.util.NoSuchElementException;
import ua.edu.gameinventory.model.Item;

/**
 * Реалізує послідовний обхід знімка предметів інвентарю.
 */
public class InventoryItemIterator implements ItemIterator {

    /** Предмети для обходу. */
    private final List<Item> items;

    /** Позиція наступного предмета. */
    private int position;

    /**
     * Створює ітератор для переданої колекції.
     *
     * @param items предмети інвентарю
     */
    public InventoryItemIterator(List<Item> items) {
        this.items = List.copyOf(items);
    }

    /**
     * Перевіряє, чи не досягнуто кінця колекції.
     *
     * @return {@code true}, якщо є наступний предмет
     */
    @Override
    public boolean hasNext() {
        return position < items.size();
    }

    /**
     * Повертає предмет і пересуває поточну позицію.
     *
     * @return наступний предмет
     * @throws NoSuchElementException якщо предметів більше немає
     */
    @Override
    public Item next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Предметів більше немає");
        }

        return items.get(position++);
    }

    /** Повертає позицію на початок колекції. */
    @Override
    public void reset() {
        position = 0;
    }
}
