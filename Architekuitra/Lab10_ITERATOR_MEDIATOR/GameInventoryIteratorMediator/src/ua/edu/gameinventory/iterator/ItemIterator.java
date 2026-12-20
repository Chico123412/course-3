package ua.edu.gameinventory.iterator;

import ua.edu.gameinventory.model.Item;

/**
 * Визначає послідовний доступ до предметів без розкриття структури колекції.
 */
public interface ItemIterator {

    /**
     * Перевіряє наявність наступного предмета.
     *
     * @return {@code true}, якщо предмет існує
     */
    boolean hasNext();

    /**
     * Повертає наступний предмет.
     *
     * @return наступний предмет
     */
    Item next();

    /** Повертає ітератор на початок колекції. */
    void reset();
}
