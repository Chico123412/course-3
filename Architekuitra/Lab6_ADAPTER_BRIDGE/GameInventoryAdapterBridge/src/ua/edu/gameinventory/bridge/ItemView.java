package ua.edu.gameinventory.bridge;

import ua.edu.gameinventory.model.Item;

/**
 * Визначає представлення предмета незалежно від способу виведення.
 */
public abstract class ItemView {

    /** Реалізація виведення інформації. */
    protected final ItemRenderer renderer;

    /**
     * Створює представлення з указаним засобом виведення.
     *
     * @param renderer засіб виведення
     */
    protected ItemView(ItemRenderer renderer) {
        this.renderer = renderer;
    }

    /**
     * Показує інформацію про предмет.
     *
     * @param item предмет
     */
    public abstract void show(Item item);
}
