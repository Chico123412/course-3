package ua.edu.gameinventory.flyweight;

/** Зберігає спільні незмінні дані одного типу предметів. */
public final class ItemType {
    /** Назва типу. */
    private final String name;
    /** Опис типу. */
    private final String description;
    /** Позначення графічного ресурсу. */
    private final String icon;

    /**
     * @param name назва типу
     * @param description опис типу
     * @param icon позначення графічного ресурсу
     */
    public ItemType(String name, String description, String icon) {
        this.name = name;
        this.description = description;
        this.icon = icon;
    }

    /** @return назва типу */
    public String getName() {
        return name;
    }

    /**
     * @param id ідентифікатор екземпляра
     * @param quantity кількість предметів
     */
    public void display(int id, int quantity) {
        System.out.println("Екземпляр " + id + ": " + name
                + ", кількість: " + quantity
                + ", опис: " + description
                + ", ресурс: " + icon);
    }
}
