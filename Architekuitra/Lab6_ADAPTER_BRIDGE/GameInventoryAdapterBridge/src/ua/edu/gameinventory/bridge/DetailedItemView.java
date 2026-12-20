package ua.edu.gameinventory.bridge;

import ua.edu.gameinventory.model.Item;

/**
 * Показує повну інформацію про предмет.
 */
public class DetailedItemView extends ItemView {

    /**
     * Створює детальне представлення.
     *
     * @param renderer засіб виведення
     */
    public DetailedItemView(ItemRenderer renderer) {
        super(renderer);
    }

    /**
     * Показує всі характеристики предмета.
     *
     * @param item предмет
     */
    @Override
    public void show(Item item) {
        renderer.render("Деталі: " + item);
    }
}
