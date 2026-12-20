package ua.edu.gameinventory.chain;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

/**
 * Зберігає дані запиту, який проходить ланцюжок перевірок.
 */
public class InventoryRequest {

    /** Доступні операції над інвентарем. */
    public enum Action {
        /** Додавання предмета. */
        ADD,
        /** Видалення предмета. */
        REMOVE
    }

    /** Персонаж, інвентар якого змінюється. */
    private final GameCharacter character;

    /** Предмет, над яким виконується операція. */
    private final Item item;

    /** Тип операції. */
    private final Action action;

    /** Роль користувача, який створив запит. */
    private final String role;

    /**
     * Створює запит до інвентарю.
     *
     * @param character персонаж
     * @param item предмет
     * @param action операція
     * @param role роль користувача
     */
    public InventoryRequest(
            GameCharacter character,
            Item item,
            Action action,
            String role
    ) {
        this.character = character;
        this.item = item;
        this.action = action;
        this.role = role;
    }

    /** @return персонаж із запиту */
    public GameCharacter getCharacter() {
        return character;
    }

    /** @return предмет із запиту */
    public Item getItem() {
        return item;
    }

    /** @return операція із запиту */
    public Action getAction() {
        return action;
    }

    /** @return роль користувача */
    public String getRole() {
        return role;
    }
}
