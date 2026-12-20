package ua.edu.gameinventory.model;

/**
 * Представляє ігрового персонажа.
 *
 * Клас відповідає лише за стан і поведінку персонажа:
 * здоров'я, екіпірування та використання предметів.
 * Це відповідає Single Responsibility Principle.
 */
public class GameCharacter {

    /**
     * Ім'я персонажа.
     */
    private final String name;

    /**
     * Поточний рівень здоров'я.
     */
    private int health;

    /**
     * Інвентар персонажа.
     */
    private final Inventory inventory;

    /**
     * Поточна екіпірована зброя.
     */
    private Weapon equippedWeapon;

    /**
     * Поточна екіпірована броня.
     */
    private Armor equippedArmor;

    /**
     * Створює персонажа зі здоров'ям 100
     * та інвентарем заданої місткості.
     *
     * @param name ім'я персонажа
     * @param inventoryCapacity місткість інвентарю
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
     * Повертає поточне здоров'я.
     *
     * @return рівень здоров'я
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
     * Повертає екіпіровану зброю.
     *
     * @return екіпірована зброя або {@code null}
     */
    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }

    /**
     * Повертає екіпіровану броню.
     *
     * @return екіпірована броня або {@code null}
     */
    public Armor getEquippedArmor() {
        return equippedArmor;
    }

    /**
     * Екіпірує передану зброю.
     *
     * @param weapon зброя для екіпірування
     */
    public void equipWeapon(Weapon weapon) {
        equippedWeapon = weapon;

        System.out.println(
                name + " екіпірував зброю \""
                        + weapon.getName()
                        + "\". Шкода: "
                        + weapon.getDamage()
        );
    }

    /**
     * Екіпірує передану броню.
     *
     * @param armor броня для екіпірування
     */
    public void equipArmor(Armor armor) {
        equippedArmor = armor;

        System.out.println(
                name + " екіпірував броню \""
                        + armor.getName()
                        + "\". Захист: "
                        + armor.getDefense()
        );
    }

    /**
     * Відновлює здоров'я персонажа.
     *
     * Максимальне значення здоров'я дорівнює 100.
     *
     * @param amount кількість здоров'я для відновлення
     */
    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }

        health = Math.min(health + amount, 100);

        System.out.println(
                name + " відновив здоров'я. "
                        + "Поточне здоров'я: " + health
        );
    }

    /**
     * Зменшує здоров'я персонажа.
     *
     * Мінімальне значення здоров'я дорівнює нулю.
     *
     * @param amount кількість отриманої шкоди
     */
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }

        health = Math.max(health - amount, 0);

        System.out.println(
                name + " отримав шкоду. "
                        + "Поточне здоров'я: " + health
        );
    }

    /**
     * Знаходить предмет в інвентарі та використовує його.
     *
     * Метод не перевіряє конкретний клас предмета.
     * Уся змінна поведінка реалізована поліморфно
     * всередині класів-нащадків Item.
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

        boolean removeAfterUse = item.use(this);

        if (removeAfterUse) {
            inventory.removeItem(item.getName());
        }
    }

    /**
     * Виводить інформацію про персонажа,
     * його екіпірування та інвентар.
     */
    public void showInformation() {
        System.out.println("\nПерсонаж: " + name);
        System.out.println("Здоров'я: " + health);

        if (equippedWeapon == null) {
            System.out.println("Зброя: не екіпірована");
        } else {
            System.out.println(
                    "Зброя: " + equippedWeapon.getName()
            );
        }

        if (equippedArmor == null) {
            System.out.println("Броня: не екіпірована");
        } else {
            System.out.println(
                    "Броня: " + equippedArmor.getName()
            );
        }

        inventory.showItems();
    }
}