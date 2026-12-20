package ua.edu.gameinventory.bridge;

/**
 * Виводить інформацію про предмет звичайним текстом.
 */
public class ConsoleItemRenderer implements ItemRenderer {

    /**
     * Виводить текст у консоль.
     *
     * @param text текст для виведення
     */
    @Override
    public void render(String text) {
        System.out.println(text);
    }
}
