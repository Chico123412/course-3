package ua.edu.gameinventory.chain;

/**
 * Визначає базову поведінку обробника в ланцюжку.
 */
public abstract class RequestHandler {

    /** Наступний обробник ланцюжка. */
    private RequestHandler next;

    /**
     * Приєднує наступний обробник.
     *
     * @param next наступний обробник
     * @return переданий обробник для побудови ланцюжка
     */
    public RequestHandler setNext(RequestHandler next) {
        this.next = next;
        return next;
    }

    /**
     * Перевіряє запит у поточному обробнику.
     *
     * @param request запит
     * @return {@code true}, якщо весь ланцюжок пройдено
     */
    public abstract boolean handle(InventoryRequest request);

    /**
     * Передає запит наступному обробнику.
     *
     * @param request запит
     * @return результат наступних перевірок
     */
    protected boolean handleNext(InventoryRequest request) {
        return next == null || next.handle(request);
    }
}
