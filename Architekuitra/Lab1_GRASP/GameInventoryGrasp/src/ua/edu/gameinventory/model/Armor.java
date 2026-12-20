package ua.edu.gameinventory.model;

/**
 * Представляє броню в інвентарі персонажа.
 * Розширює базовий предмет показником захисту.
 */
public class Armor extends Item {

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
     * Використовує броню шляхом її екіпірування.
     */
    @Override
    public void use() {
        System.out.println(
                "Броню \"" + getName()
                        + "\" екіпіровано. Захист: " + defense
        );
    }

    /**
     * Формує текстове представлення броні.
     *
     * @return інформація про броню та її захист
     */
    @Override
    public String toString() {
        return super.toString() + ", захист: " + defense;
    }
}
