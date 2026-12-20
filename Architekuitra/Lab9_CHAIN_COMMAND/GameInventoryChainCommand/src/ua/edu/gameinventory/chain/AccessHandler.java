package ua.edu.gameinventory.chain;

/**
 * Перевіряє право користувача на виконання операції.
 */
public class AccessHandler extends RequestHandler {

    /**
     * Дозволяє видалення лише користувачеві з роллю ADMIN.
     *
     * @param request запит
     * @return результат ланцюжка
     */
    @Override
    public boolean handle(InventoryRequest request) {
        boolean removing = request.getAction()
                == InventoryRequest.Action.REMOVE;
        boolean administrator = "ADMIN".equalsIgnoreCase(
                request.getRole()
        );

        if (removing && !administrator) {
            System.out.println("Ланцюжок: недостатньо прав для видалення");
            return false;
        }

        System.out.println("Ланцюжок: перевірку доступу пройдено");
        return handleNext(request);
    }
}
