package ua.edu.gameinventory.memento;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Зберігає історію знімків, не змінюючи їхній вміст.
 */
public class InventoryHistory {

    /** Стек збережених станів. */
    private final Deque<InventoryMemento> history = new ArrayDeque<>();

    /**
     * Зберігає поточний стан власника.
     *
     * @param originator власник стану
     */
    public void save(InventoryOriginator originator) {
        history.push(originator.save());
    }

    /**
     * Відновлює останній збережений стан.
     *
     * @param originator власник стану
     */
    public void restoreLast(InventoryOriginator originator) {
        if (history.isEmpty()) {
            System.out.println("Memento: збережених станів немає");
            return;
        }

        originator.restore(history.pop());
    }

    /**
     * Повертає кількість збережених станів.
     *
     * @return кількість знімків
     */
    public int size() {
        return history.size();
    }
}
