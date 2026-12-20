package ua.edu.gameinventory.decorator;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

/** Додає предмету магічний ефект без зміни його класу. */
public class EnchantedItemDecorator extends ItemDecorator {
    /** Сила магічного ефекту. */
    private final int magicPower;

    /**
     * @param wrappedItem предмет для покращення
     * @param magicPower сила магічного ефекту
     */
    public EnchantedItemDecorator(Item wrappedItem, int magicPower) {
        super(wrappedItem);
        this.magicPower = magicPower;
    }

    /**
     * @param character персонаж
     * @return результат використання базового предмета
     */
    @Override
    public boolean use(GameCharacter character) {
        System.out.println("Магічний ефект предмета: " + magicPower);
        return super.use(character);
    }

    /** @return копія декорованого предмета */
    @Override
    public Item copy() {
        return new EnchantedItemDecorator(wrappedItem.copy(), magicPower);
    }

    /** @return опис предмета з магічним ефектом */
    @Override
    public String getDescription() {
        return wrappedItem.getDescription()
                + ", магічна сила: " + magicPower;
    }
}
