package ua.edu.gameinventory.proxy;

import ua.edu.gameinventory.model.GameCharacter;

/** Контролює доступ користувача до небезпечних операцій інвентарю. */
public class InventoryAccessProxy implements InventoryAccess {
    /** Реальний об'єкт доступу. */
    private final InventoryAccess realAccess;
    /** Ознака дозволу на зміну інвентарю. */
    private final boolean canModify;

    /**
     * @param realAccess реальний об'єкт доступу
     * @param canModify дозвіл на зміну інвентарю
     */
    public InventoryAccessProxy(
            InventoryAccess realAccess,
            boolean canModify
    ) {
        this.realAccess = realAccess;
        this.canModify = canModify;
    }

    /** @param character персонаж */
    @Override
    public void showInventory(GameCharacter character) {
        System.out.println("Proxy: перегляд дозволено");
        realAccess.showInventory(character);
    }

    /**
     * @param character персонаж
     * @param itemName назва предмета
     */
    @Override
    public void removeItem(GameCharacter character, String itemName) {
        if (!canModify) {
            System.out.println("Proxy: видалення заборонено");
            return;
        }
        System.out.println("Proxy: видалення дозволено");
        realAccess.removeItem(character, itemName);
    }
}
