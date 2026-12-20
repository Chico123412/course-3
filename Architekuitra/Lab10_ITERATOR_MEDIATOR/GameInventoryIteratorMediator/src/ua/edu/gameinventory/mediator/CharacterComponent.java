package ua.edu.gameinventory.mediator;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

/**
 * Передає дії персонажа посереднику, не звертаючись до інших компонентів напряму.
 */
public class CharacterComponent extends GameComponent {

    /** Персонаж, який виконує дії. */
    private final GameCharacter character;

    /**
     * Створює компонент персонажа.
     *
     * @param character персонаж
     */
    public CharacterComponent(GameCharacter character) {
        this.character = character;
    }

    /**
     * Повідомляє про підняття предмета.
     *
     * @param item предмет
     */
    public void pickUp(Item item) {
        mediator.notify(this, GameEvent.PICK_UP, item);
    }

    /**
     * Повідомляє про використання предмета.
     *
     * @param item предмет
     */
    public void use(Item item) {
        mediator.notify(this, GameEvent.USE, item);
    }

    /** Просить показати інвентар. */
    public void showInventory() {
        mediator.notify(this, GameEvent.SHOW, null);
    }

    /**
     * Повертає персонажа компонента.
     *
     * @return персонаж
     */
    public GameCharacter getCharacter() {
        return character;
    }
}
