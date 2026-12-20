package ua.edu.gameinventory.model;

public class Consumable extends Item {


    private final int healthRestore;


    public Consumable(
            String name,
            double weight,
            String description,
            int healthRestore
    ) {
        super(name, weight, description);
        this.healthRestore = healthRestore;
    }


    public int getHealthRestore() {
        return healthRestore;
    }


    @Override
    public boolean use(GameCharacter character) {
        System.out.println(
                "Використано предмет \"" + getName()
                        + "\". Відновлення здоров'я: "
                        + healthRestore
        );

        character.heal(healthRestore);
        return true;
    }

    @Override
    public Item copy() {
        return new Consumable(
                getName(), getWeight(), getDescription(), healthRestore
        );
    }

    @Override
    public String toString() {
        return super.toString()
                + ", відновлення здоров'я: "
                + healthRestore;
    }
}
