package ua.edu.gameinventory.chain;

/**
 * Перевіряє наявність обов'язкових даних запиту.
 */
public class RequestDataHandler extends RequestHandler {

    /**
     * Перевіряє персонажа, предмет, операцію та роль.
     *
     * @param request запит
     * @return результат ланцюжка
     */
    @Override
    public boolean handle(InventoryRequest request) {
        if (request == null
                || request.getCharacter() == null
                || request.getItem() == null
                || request.getAction() == null
                || request.getRole() == null
                || request.getRole().isBlank()) {
            System.out.println("Ланцюжок: запит містить неповні дані");
            return false;
        }

        System.out.println("Ланцюжок: дані запиту коректні");
        return handleNext(request);
    }
}
