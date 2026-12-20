package ua.edu.gameinventory.model;

/**
 * Представляє витратний лікувальний предмет.
 * Після використання відновлює певну кількість здоров'я
 * та видаляється з інвентарю персонажа.
 */
public class Consumable extends Item {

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
     * Повертає кількість здоров'я, яку відновлює предмет.
     *
     * @return кількість відновленого здоров'я
     */
    public int getHealthRestore() {
        return healthRestore;
    }

    /**
     * Використовує лікувальний предмет.
     */
    @Override
    public void use() {
        System.out.println(
                "Використано предмет \"" + getName()
                        + "\". Відновлено здоров'я: "
                        + healthRestore
        );
    }

    /**
     * Формує текстове представлення витратного предмета.
     *
     * @return інформація про предмет і відновлення здоров'я
     */
    @Override
    public String toString() {
        return super.toString()
                + ", відновлення здоров'я: " + healthRestore;
    }
}