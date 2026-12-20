package ua.edu.gameinventory.model;

public class GameCharacter {


    private final String name;


    private int health;


    private final Inventory inventory;


    private Weapon equippedWeapon;


    private Armor equippedArmor;


    public GameCharacter(
            String name,
            int inventoryCapacity
    ) {
        this.name = name;
        this.health = 100;
        this.inventory = new Inventory(inventoryCapacity);
    }


    public String getName() {
        return name;
    }


    public int getHealth() {
        return health;
    }


    public Inventory getInventory() {
        return inventory;
    }


    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }


    public Armor getEquippedArmor() {
        return equippedArmor;
    }

    public void equipWeapon(Weapon weapon) {
        equippedWeapon = weapon;

        System.out.println(
                name + " екіпірував зброю \""
                        + weapon.getName()
                        + "\". Шкода: "
                        + weapon.getDamage()
        );
    }


    public void equipArmor(Armor armor) {
        equippedArmor = armor;

        System.out.println(
                name + " екіпірував броню \""
                        + armor.getName()
                        + "\". Захист: "
                        + armor.getDefense()
        );
    }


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