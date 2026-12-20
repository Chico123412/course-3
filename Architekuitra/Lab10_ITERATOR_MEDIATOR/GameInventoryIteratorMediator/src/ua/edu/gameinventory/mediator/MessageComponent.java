package ua.edu.gameinventory.mediator;

/**
 * Виводить повідомлення, сформовані посередником.
 */
public class MessageComponent extends GameComponent {

    /**
     * Виводить повідомлення в консоль.
     *
     * @param message текст повідомлення
     */
    public void showMessage(String message) {
        System.out.println("Посередник: " + message);
    }
}
