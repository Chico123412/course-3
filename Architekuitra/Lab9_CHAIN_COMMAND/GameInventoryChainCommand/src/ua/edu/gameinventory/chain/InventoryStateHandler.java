package ua.edu.gameinventory.chain;

import ua.edu.gameinventory.model.Inventory;

/**
 * Перевіряє стан інвентарю перед зміною.
 */
public class InventoryStateHandler extends RequestHandler {

    /**
     * Перевіряє наявність вільного місця або потрібного предмета.
     *
     * @param request запит
     * @return результат ланцюжка
     */
    @Override
    public boolean handle(InventoryRequest request) {
        Inventory inventory = request.getCharacter().getInventory();

        if (request.getAction() == InventoryRequest.Action.ADD
                && inventory.isFull()) {
            System.out.println("Ланцюжок: інвентар заповнений");
            return false;
        }

        if (request.getAction() == InventoryRequest.Action.REMOVE
                && inventory.findItem(request.getItem().getName()) == null) {
            System.out.println("Ланцюжок: предмет для видалення відсутній");
            return false;
        }

        System.out.println("Ланцюжок: стан інвентарю дозволяє операцію");
        return handleNext(request);
    }
}
