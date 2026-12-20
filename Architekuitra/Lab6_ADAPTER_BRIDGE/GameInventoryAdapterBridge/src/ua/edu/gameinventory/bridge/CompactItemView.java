package ua.edu.gameinventory.bridge;

import ua.edu.gameinventory.model.Item;

/**
 * Показує скорочену інформацію про предмет.
 */
public class CompactItemView extends ItemView {

    /**
     * Створює скорочене представлення.
     *
     * @param renderer засіб виведення
     */
    public CompactItemView(ItemRenderer renderer) {
        super(renderer);
    }

    /**
     * Показує назву предмета.
     *
     * @param item предмет
     */
    @Override
    public void show(Item item) {
        renderer.render("Предмет: " + item.getName());
    }
}
