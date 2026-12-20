package ua.edu.gameinventory.model;

public class Weapon extends Item {


    private final int damage;


    public Weapon(
            String name,
            double weight,
            String description,
            int damage
    ) {
        super(name, weight, description);
        this.damage = damage;
    }


    public int getDamage() {
        return damage;
    }


    @Override
    public boolean use(GameCharacter character) {
        character.equipWeapon(this);
        return false;
    }


    @Override
    public Item copy() {
        return new Weapon(
                getName(), getWeight(), getDescription(), damage
        );
    }


    @Override
    public String toString() {
        return super.toString() + ", шкода: " + damage;
    }
}
