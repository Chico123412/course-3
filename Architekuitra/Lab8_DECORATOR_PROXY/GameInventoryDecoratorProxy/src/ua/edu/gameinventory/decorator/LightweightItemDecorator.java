package ua.edu.gameinventory.decorator;

import ua.edu.gameinventory.model.Item;

/** Зменшує вагу предмета без зміни початкового класу. */
public class LightweightItemDecorator extends ItemDecorator {
    /** Множник ваги. */
    private final double factor;

    /**
     * @param wrappedItem предмет для полегшення
     * @param factor множник ваги
     */
    public LightweightItemDecorator(Item wrappedItem, double factor) {
        super(wrappedItem);
        if (factor <= 0.0 || factor > 1.0) {
            throw new IllegalArgumentException(
                    "Множник має бути більшим за 0 і не більшим за 1"
            );
        }
        this.factor = factor;
    }

    /** @return зменшена вага предмета */
    @Override
    public double getWeight() {
        return wrappedItem.getWeight() * factor;
    }

    /** @return копія декорованого предмета */
    @Override
    public Item copy() {
        return new LightweightItemDecorator(wrappedItem.copy(), factor);
    }
}
