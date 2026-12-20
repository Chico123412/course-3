package ua.edu.gameinventory.model;

/**
 * Представляє зброю, яку може екіпірувати персонаж.
 *
 * Об'єкт Weapon може використовуватися всюди,
 * де очікується Item, що відповідає принципу
 * Liskov Substitution Principle.
 */
public class Weapon extends Item {

    /** Передає конкретний тип предмета відвідувачу.
     * @param visitor відвідувач */
    @Override
    public void accept(ua.edu.gameinventory.visitor.ItemVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Показник шкоди зброї.
     */
    private final int damage;

    /**
     * Створює нову зброю.
     *
     * @param name назва зброї
     * @param weight вага зброї
     * @param description опис зброї
     * @param damage показник шкоди
     */
    public Weapon(
            String name,
            double weight,
            String description,
            int damage
    ) {
        super(name, weight, description);
        this.damage = damage;
    }

    /**
     * Повертає показник шкоди.
     *
     * @return показник шкоди зброї
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Екіпірує зброю для переданого персонажа.
     *
     * @param character персонаж, який екіпірує зброю
     * @return {@code false}, оскільки зброя
     *         не зникає після використання
     */
    @Override
    public boolean use(GameCharacter character) {
        character.equipWeapon(this);
        return false;
    }

    /**
     * Створює копію цієї зброї.
     *
     * @return новий незалежний об'єкт Weapon
     */
    @Override
    public Item copy() {
        return new Weapon(
                getName(), getWeight(), getDescription(), damage
        );
    }

    /**
     * Формує текстове представлення зброї.
     *
     * @return інформація про зброю
     */
    @Override
    public String toString() {
        return super.toString() + ", шкода: " + damage;
    }
}
