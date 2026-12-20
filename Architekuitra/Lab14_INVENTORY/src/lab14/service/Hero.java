package lab14.service;

final class Hero {
    private int health;
    private final Inventory inventory;

    Hero(int health, Inventory inventory) {
        this.health = health;
        this.inventory = inventory;
    }

    void equip(Item item) {
        inventory.requireOwned(item);
        if (item.kind() != Item.Kind.WEAPON) {
            throw new IllegalArgumentException("Екіпірувати можна тільки зброю.");
        }
        inventory.equip(item);
    }

    void drink(Item item) {
        inventory.requireOwned(item);
        if (item.kind() != Item.Kind.POTION) throw new IllegalArgumentException("Це не зілля.");
        if (health == 100) throw new IllegalArgumentException("Здоров'я вже повне.");
        health = Math.min(100, health + item.healing());
        inventory.consume(item);
    }

    int health() { return health; }
    Inventory inventory() { return inventory; }
}
