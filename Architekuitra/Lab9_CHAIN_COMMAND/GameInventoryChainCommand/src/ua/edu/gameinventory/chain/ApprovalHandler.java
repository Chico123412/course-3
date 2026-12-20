package ua.edu.gameinventory.chain;

/**
 * Завершує ланцюжок після успішного проходження перевірок.
 */
public class ApprovalHandler extends RequestHandler {

    /**
     * Підтверджує оброблений запит.
     *
     * @param request запит
     * @return завжди {@code true}
     */
    @Override
    public boolean handle(InventoryRequest request) {
        System.out.println("Ланцюжок: запит схвалено");
        return handleNext(request);
    }
}
