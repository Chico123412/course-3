package ua.edu.gameinventory.mediator;

import ua.edu.gameinventory.model.Item;

/**
 * Координує персонажа, інвентар і повідомлення без їх прямих залежностей.
 */
public class InventoryMediator implements GameMediator {

    /** Компонент персонажа. */
    private final CharacterComponent characterComponent;

    /** Компонент інвентарю. */
    private final InventoryComponent inventoryComponent;

    /** Компонент повідомлень. */
    private final MessageComponent messageComponent;

    /**
     * Створює посередника та підключає всі компоненти.
     *
     * @param characterComponent компонент персонажа
     * @param inventoryComponent компонент інвентарю
     * @param messageComponent компонент повідомлень
     */
    public InventoryMediator(
            CharacterComponent characterComponent,
            InventoryComponent inventoryComponent,
            MessageComponent messageComponent
    ) {
        this.characterComponent = characterComponent;
        this.inventoryComponent = inventoryComponent;
        this.messageComponent = messageComponent;
        characterComponent.setMediator(this);
        inventoryComponent.setMediator(this);
        messageComponent.setMediator(this);
    }

    /**
     * Координує дії компонентів залежно від події.
     *
     * @param sender компонент-відправник
     * @param event тип події
     * @param item предмет події або {@code null}
     */
    @Override
    public void notify(GameComponent sender, GameEvent event, Item item) {
        if (sender != characterComponent) {
            messageComponent.showMessage("невідомий відправник події");
            return;
        }

        switch (event) {
            case PICK_UP -> pickUpItem(item);
            case USE -> useItem(item);
            case SHOW -> inventoryComponent.show();
        }
    }

    /**
     * Координує додавання предмета.
     *
     * @param item предмет
     */
    private void pickUpItem(Item item) {
        if (item != null && inventoryComponent.add(item)) {
            messageComponent.showMessage(
                    "персонаж підібрав \"" + item.getName() + "\""
            );
        }
    }

    /**
     * Координує використання предмета.
     *
     * @param item предмет
     */
    private void useItem(Item item) {
        if (item == null) {
            messageComponent.showMessage("предмет не вказано");
            return;
        }

        inventoryComponent.use(characterComponent.getCharacter(), item);
        messageComponent.showMessage(
                "оброблено використання \"" + item.getName() + "\""
        );
    }
}
