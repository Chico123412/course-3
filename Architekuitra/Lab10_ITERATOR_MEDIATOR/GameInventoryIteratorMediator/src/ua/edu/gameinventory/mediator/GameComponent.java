package ua.edu.gameinventory.mediator;

/**
 * Є базовим класом компонентів, які спілкуються через посередника.
 */
public abstract class GameComponent {

    /** Посередник для передавання подій. */
    protected GameMediator mediator;

    /**
     * Установлює посередника компонента.
     *
     * @param mediator посередник
     */
    public void setMediator(GameMediator mediator) {
        this.mediator = mediator;
    }
}
