package ua.edu.gameinventory.proxy;

import ua.edu.gameinventory.model.GameCharacter;

/** Визначає операції доступу до інвентарю. */
public interface InventoryAccess {
    /** @param character персонаж */
    void showInventory(GameCharacter character);

    /**
     * @param character персонаж
     * @param itemName назва предмета
     */
    void removeItem(GameCharacter character, String itemName);
}
