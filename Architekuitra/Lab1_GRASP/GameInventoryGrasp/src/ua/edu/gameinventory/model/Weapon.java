package ua.edu.gameinventory.model;

/**
 * Представляє зброю в інвентарі персонажа.
 * Розширює базовий предмет показником завданої шкоди.
 */
public class Weapon extends Item {

    /**
     * Кількість шкоди, яку може завдати зброя.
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
     * Повертає показник шкоди зброї.
     *
     * @return кількість шкоди
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Використовує зброю шляхом її екіпірування.
     */
    @Override
    public void use() {
        System.out.println(
                "Зброю \"" + getName()
                        + "\" екіпіровано. Шкода: " + damage
        );
    }

    /**
     * Формує текстове представлення зброї.
     *
     * @return інформація про зброю та її шкоду
     */
    @Override
    public String toString() {
        return super.toString() + ", шкода: " + damage;
    }
}