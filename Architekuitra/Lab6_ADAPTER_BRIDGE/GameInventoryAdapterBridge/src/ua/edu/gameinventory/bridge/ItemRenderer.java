package ua.edu.gameinventory.bridge;

/**
 * Визначає спосіб виведення інформації про предмет.
 */
public interface ItemRenderer {

    /**
     * Виводить переданий текст.
     *
     * @param text текст для виведення
     */
    void render(String text);
}
