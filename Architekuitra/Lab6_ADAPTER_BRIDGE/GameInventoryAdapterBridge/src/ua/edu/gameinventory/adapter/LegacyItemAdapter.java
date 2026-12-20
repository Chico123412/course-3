package ua.edu.gameinventory.adapter;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

/**
 * Перетворює предмет старого формату на Item.
 */
public class LegacyItemAdapter extends Item {

    /** Адаптований предмет старої системи. */
    private final LegacyGameItem legacyItem;

    /**
     * Створює адаптер для старого предмета.
     *
     * @param legacyItem старий предмет
     */
    public LegacyItemAdapter(LegacyGameItem legacyItem) {
        super(
                legacyItem.readTitle(),
                legacyItem.readMass(),
                legacyItem.readDetails()
        );
        this.legacyItem = legacyItem;
    }

    /**
     * Використовує предмет через старий інтерфейс.
     *
     * @param character персонаж
     * @return {@code false}
     */
    @Override
    public boolean use(GameCharacter character) {
        legacyItem.activate();
        System.out.println(
                "Предмет використав персонаж "
                        + character.getName()
        );
        return false;
    }

    /**
     * Створює копію адаптованого предмета.
     *
     * @return копія адаптера
     */
    @Override
    public Item copy() {
        LegacyGameItem copy = new LegacyGameItem(
                legacyItem.readTitle(),
                legacyItem.readMass(),
                legacyItem.readDetails(),
                legacyItem.readPower()
        );
        return new LegacyItemAdapter(copy);
    }

    /**
     * Повертає силу старого предмета.
     *
     * @return сила предмета
     */
    public int getPower() {
        return legacyItem.readPower();
    }

    /**
     * Формує текстове представлення предмета.
     *
     * @return інформація про предмет
     */
    @Override
    public String toString() {
        return super.toString() + ", сила: " + getPower();
    }
}
