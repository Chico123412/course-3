package ua.edu.gameinventory.bridge;

/**
 * Виводить інформацію про предмет у текстовій рамці.
 */
public class FramedItemRenderer implements ItemRenderer {

    /**
     * Виводить текст у рамці.
     *
     * @param text текст для виведення
     */
    @Override
    public void render(String text) {
        String border = "=".repeat(text.length() + 4);
        System.out.println(border);
        System.out.println("| " + text + " |");
        System.out.println(border);
    }
}
