package ua.edu.gameinventory.model;

/**
 * Абстрактний базовий клас для всіх предметів гри.
 * Містить спільні характеристики предметів та визначає
 * загальну операцію їх використання.
 */
public abstract class Item {

    /**
     * Назва предмета.
     */
    private final String name;

    /**
     * Вага предмета.
     */
    private final double weight;

    /**
     * Текстовий опис призначення предмета.
     */
    private final String description;

    /**
     * Створює предмет із заданими характеристиками.
     *
     * @param name назва предмета
     * @param weight вага предмета
     * @param description опис предмета
     */
    public Item(String name, double weight, String description) {
        this.name = name;
        this.weight = weight;
        this.description = description;
    }

    /**
     * Повертає назву предмета.
     *
     * @return назва предмета
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає вагу предмета.
     *
     * @return вага предмета
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Повертає опис предмета.
     *
     * @return текстовий опис предмета
     */
    public String getDescription() {
        return description;
    }

    /**
     * Використовує предмет.
     * Конкретна поведінка визначається у класах-нащадках.
     */
    public abstract void use();

    /**
     * Формує текстове представлення предмета.
     *
     * @return назва, опис і вага предмета
     */
    @Override
    public String toString() {
        return name + " — " + description + ", вага: " + weight;
    }
}