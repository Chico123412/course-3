package ua.edu.gameinventory.objectpool;

import ua.edu.gameinventory.model.Item;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Зберігає та повторно видає створені ігрові предмети.
 */
public class ItemPool {

    /** Функція створення нових предметів. */
    private final Supplier<Item> itemFactory;

    /** Доступні для використання предмети. */
    private final Deque<Item> availableItems = new ArrayDeque<>();

    /** Предмети, які зараз видані з пулу. */
    private final Set<Item> borrowedItems = new HashSet<>();

    /**
     * Створює пул із заданою початковою кількістю предметів.
     *
     * @param itemFactory функція створення предмета
     * @param initialSize початкова кількість предметів
     */
    public ItemPool(
            Supplier<Item> itemFactory,
            int initialSize
    ) {
        if (itemFactory == null) {
            throw new IllegalArgumentException(
                    "Фабрика предметів не може бути null"
            );
        }

        if (initialSize < 0) {
            throw new IllegalArgumentException(
                    "Розмір пулу не може бути від'ємним"
            );
        }

        this.itemFactory = itemFactory;

        for (int i = 0; i < initialSize; i++) {
            availableItems.addLast(itemFactory.get());
        }
    }

    /**
     * Видає доступний предмет або створює новий.
     *
     * @return предмет із пулу
     */
    public Item acquire() {
        Item item = availableItems.pollFirst();

        if (item == null) {
            item = itemFactory.get();
        }

        borrowedItems.add(item);
        return item;
    }

    /**
     * Повертає предмет до пулу.
     *
     * @param item предмет для повернення
     * @return {@code true}, якщо предмет повернено
     */
    public boolean release(Item item) {
        if (!borrowedItems.remove(item)) {
            return false;
        }

        availableItems.addLast(item);
        return true;
    }

    /**
     * Повертає кількість доступних предметів.
     *
     * @return кількість доступних предметів
     */
    public int getAvailableCount() {
        return availableItems.size();
    }

    /**
     * Повертає кількість виданих предметів.
     *
     * @return кількість виданих предметів
     */
    public int getBorrowedCount() {
        return borrowedItems.size();
    }
}
