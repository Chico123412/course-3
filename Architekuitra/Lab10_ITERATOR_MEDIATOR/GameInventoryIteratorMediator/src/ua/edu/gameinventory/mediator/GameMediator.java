package ua.edu.gameinventory.mediator;

import ua.edu.gameinventory.model.Item;

/**
 * Визначає обмін подіями між компонентами через посередника.
 */
public interface GameMediator {

    /**
     * Обробляє подію від одного з компонентів.
     *
     * @param sender компонент-відправник
     * @param event тип події
     * @param item предмет події або {@code null}
     */
    void notify(GameComponent sender, GameEvent event, Item item);
}
