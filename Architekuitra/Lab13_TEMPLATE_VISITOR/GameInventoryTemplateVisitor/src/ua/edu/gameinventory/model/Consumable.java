package ua.edu.gameinventory.model;

/**
 * Представляє витратний лікувальний предмет.
 *
 * Після використання предмет відновлює здоров'я
 * персонажа та видаляється з інвентарю.
 */
public class Consumable extends Item {

    /** Передає конкретний тип предмета відвідувачу.
     * @param visitor відвідувач */
    @Override
    public void accept(ua.edu.gameinventory.visitor.ItemVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Кількість здоров'я, яку відновлює предмет.
     */
    private final int healthRestore;

    /**
     * Створює новий витратний предмет.
     *
     * @param name назва предмета
     * @param weight вага предмета
     * @param description опис предмета
     * @param healthRestore кількість відновленого здоров'я
     */
    public Consumable(
            String name,
            double weight,
            String description,
            int healthRestore
    ) {
        super(name, weight, description);
        this.healthRestore = healthRestore;
    }

    /**
     * Повертає кількість здоров'я,
     * яку відновлює предмет.
     *
     * @return кількість відновленого здоров'я
     */
    public int getHealthRestore() {
        return healthRestore;
    }

    /**
     * Відновлює здоров'я переданого персонажа.
     *
     * @param character персонаж, який використовує предмет
     * @return {@code true}, оскільки витратний предмет
     *         потрібно видалити після використання
     */
    @Override
    public boolean use(GameCharacter character) {
        System.out.println(
                "Використано предмет \"" + getName()
                        + "\". Відновлення здоров'я: "
                        + healthRestore
        );

        character.heal(healthRestore);
        return true;
    }

    /**
     * Створює копію цього витратного предмета.
     *
     * @return новий незалежний об'єкт Consumable
     */
    @Override
    public Item copy() {
        return new Consumable(
                getName(), getWeight(), getDescription(), healthRestore
        );
    }

    /**
     * Формує текстове представлення витратного предмета.
     *
     * @return інформація про предмет
     */
    @Override
    public String toString() {
        return super.toString()
                + ", відновлення здоров'я: "
                + healthRestore;
    }
}
