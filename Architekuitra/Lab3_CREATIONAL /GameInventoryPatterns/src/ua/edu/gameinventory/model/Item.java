package ua.edu.gameinventory.model;


public abstract class Item {


    private final String name;


    private final double weight;


    private final String description;


    protected Item(
            String name,
            double weight,
            String description
    ) {
        this.name = name;
        this.weight = weight;
        this.description = description;
    }


    public String getName() {
        return name;
    }


    public double getWeight() {
        return weight;
    }


    public String getDescription() {
        return description;
    }


    public abstract boolean use(GameCharacter character);


    public abstract Item copy();


    @Override
    public String toString() {
        return name + " — " + description + ", вага: " + weight;
    }
}
