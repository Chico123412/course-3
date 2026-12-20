package ua.edu.gameinventory.model;

/**
 * Представляє ігрового персонажа.
 * Зберігає ім'я, рівень здоров'я та власний інвентар.
 *
 * Клас реалізує принцип GRASP Creator,
 * оскільки створює об'єкт {@link Inventory},
 * яким володіє протягом свого існування.
 */
public class GameCharacter {

    /**
     * Ім'я персонажа.
     */
    private final String name;

    /**
     * Поточний рівень здоров'я персонажа.
     */
    private int health;

    /**
     * Інвентар, який належить персонажу.
     */
    private final Inventory inventory;

    /**
     * Створює персонажа зі здоров'ям 100
     * і порожнім інвентарем заданої місткості.
     *
     * @param name ім'я персонажа
     * @param inventoryCapacity максимальна місткість інвентарю
     */
    public GameCharacter(
            String name,
            int inventoryCapacity
    ) {
        this.name = name;
        this.health = 100;
        this.inventory = new Inventory(inventoryCapacity);
    }

    /**
     * Повертає ім'я персонажа.
     *
     * @return ім'я персонажа
     */
    public String getName() {
        return name;
    }

    /**
     * Повертає поточний рівень здоров'я.
     *
     * @return рівень здоров'я персонажа
     */
    public int getHealth() {
        return health;
    }

    /**
     * Повертає інвентар персонажа.
     *
     * @return інвентар персонажа
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Відновлює здоров'я персонажа.
     * Максимальний рівень здоров'я становить 100.
     *
     * @param amount кількість здоров'я для відновлення
     */
    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }

        health += amount;

        if (health > 100) {
            health = 100;
        }

        System.out.println(
                name + " відновив здоров'я. "
                        + "Поточне здоров'я: " + health
        );
    }

    /**
     * Зменшує здоров'я персонажа.
     * Значення здоров'я не може бути меншим за нуль.
     *
     * @param amount кількість отриманої шкоди
     */
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }

        health -= amount;

        if (health < 0) {
            health = 0;
        }

        System.out.println(
                name + " отримав шкоду. "
                        + "Поточне здоров'я: " + health
        );
    }

    /**
     * Знаходить і використовує предмет з інвентарю.
     *
     * Метод викликає поліморфну операцію
     * {@link Item#use()}. Якщо предмет є витратним,
     * він відновлює здоров'я та видаляється з інвентарю.
     *
     * @param itemName назва предмета
     */
    public void useItem(String itemName) {
        Item item = inventory.findItem(itemName);

        if (item == null) {
            System.out.println(
                    "Персонаж " + name
                            + " не має предмета \""
                            + itemName + "\"."
            );
            return;
        }

        item.use();

        if (item instanceof Consumable consumable) {
            heal(consumable.getHealthRestore());
            inventory.removeItem(item.getName());
        }
    }

    /**
     * Виводить у консоль інформацію про персонажа
     * та вміст його інвентарю.
     */
    public void showInformation() {
        System.out.println("\nПерсонаж: " + name);
        System.out.println("Здоров'я: " + health);
        inventory.showItems();
    }
}