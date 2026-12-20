package ua.edu.gameinventory.proxy;

import ua.edu.gameinventory.controller.InventoryController;
import ua.edu.gameinventory.model.GameCharacter;

/** Виконує реальні операції з інвентарем через контролер. */
public class RealInventoryAccess implements InventoryAccess {
    /** Контролер системи інвентарю. */
    private final InventoryController controller;

    /** @param controller контролер інвентарю */
    public RealInventoryAccess(InventoryController controller) {
        this.controller = controller;
    }

    /** @param character персонаж */
    @Override
    public void showInventory(GameCharacter character) {
        controller.showInventory(character);
    }

    /**
     * @param character персонаж
     * @param itemName назва предмета
     */
    @Override
    public void removeItem(GameCharacter character, String itemName) {
        controller.removeItem(character, itemName);
    }
}
