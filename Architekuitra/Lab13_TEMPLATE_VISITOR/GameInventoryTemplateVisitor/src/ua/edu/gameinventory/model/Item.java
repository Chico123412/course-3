package ua.edu.gameinventory.model;

/**
 * Абстрактний базовий клас усіх предметів гри.
 *
 * Нові типи предметів додаються шляхом успадкування
 * без зміни вже створених класів, що відповідає
 * принципу Open/Closed Principle. Також клас є
 * базовим прототипом для створення копій предметів.
 */
public abstract class Item {

    /** Приймає відвідувача для виконання зовнішньої операції.
     * @param visitor відвідувач предмета */
    public abstract void accept(ua.edu.gameinventory.visitor.ItemVisitor visitor);

    /**
     * Назва предмета.
     */
    private final String name;

    /**
     * Вага предмета.
     */
    private final double weight;

    /**
     * Текстовий опис предмета.
     */
    private final String description;

    /**
     * Створює предмет із заданими характеристиками.
     *
     * @param name назва предмета
     * @param weight вага предмета
     * @param description опис предмета
     */
    protected Item(
            String name,
            double weight,
            String description
    ) {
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
     * @return опис предмета
     */
    public String getDescription() {
        return description;
    }

    /**
     * Застосовує дію предмета до персонажа.
     *
     * Кожен клас-нащадок реалізує цей метод
     * відповідно до призначення конкретного предмета.
     *
     * @param character персонаж, який використовує предмет
     * @return {@code true}, якщо після використання предмет
     *         потрібно видалити з інвентарю;
     *         інакше {@code false}
     */
    public abstract boolean use(GameCharacter character);

    /**
     * Створює незалежну копію конкретного предмета.
     * Кожен клас-нащадок копіює власні додаткові поля.
     *
     * @return новий предмет із такими самими характеристиками
     */
    public abstract Item copy();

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
