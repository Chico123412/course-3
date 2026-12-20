package ua.edu.gameinventory.model;

public class Armor extends Item {


    private final int defense;


    public Armor(
            String name,
            double weight,
            String description,
            int defense
    ) {
        super(name, weight, description);
        this.defense = defense;
    }


    public int getDefense() {
        return defense;
    }


    @Override
    public boolean use(GameCharacter character) {
        character.equipArmor(this);
        return false;
    }


    @Override
    public Item copy() {
        return new Armor(
                getName(), getWeight(), getDescription(), defense
        );
    }


    @Override
    public String toString() {
        return super.toString() + ", захист: " + defense;
    }
}
