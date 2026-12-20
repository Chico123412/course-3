package ua.edu.gameinventory.model;

/**
 * Представляє броню, яку може екіпірувати персонаж.
 *
 * Об'єкт Armor повністю підтримує контракт Item
 * і може замінювати базовий тип без порушення
 * поведінки програми.
 */
public class Armor extends Item {

    /** Передає конкретний тип предмета відвідувачу.
     * @param visitor відвідувач */
    @Override
    public void accept(ua.edu.gameinventory.visitor.ItemVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Показник захисту броні.
     */
    private final int defense;

    /**
     * Створює нову броню.
     *
     * @param name назва броні
     * @param weight вага броні
     * @param description опис броні
     * @param defense показник захисту
     */
    public Armor(
            String name,
            double weight,
            String description,
            int defense
    ) {
        super(name, weight, description);
        this.defense = defense;
    }

    /**
     * Повертає показник захисту.
     *
     * @return показник захисту броні
     */
    public int getDefense() {
        return defense;
    }

    /**
     * Екіпірує броню для переданого персонажа.
     *
     * @param character персонаж, який екіпірує броню
     * @return {@code false}, оскільки броня
     *         не зникає після використання
     */
    @Override
    public boolean use(GameCharacter character) {
        character.equipArmor(this);
        return false;
    }

    /**
     * Створює копію цієї броні.
     *
     * @return новий незалежний об'єкт Armor
     */
    @Override
    public Item copy() {
        return new Armor(
                getName(), getWeight(), getDescription(), defense
        );
    }

    /**
     * Формує текстове представлення броні.
     *
     * @return інформація про броню
     */
    @Override
    public String toString() {
        return super.toString() + ", захист: " + defense;
    }
}
