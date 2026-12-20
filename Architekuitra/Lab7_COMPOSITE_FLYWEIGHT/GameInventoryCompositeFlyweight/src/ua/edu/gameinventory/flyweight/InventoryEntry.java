package ua.edu.gameinventory.flyweight;

/** Зберігає унікальні дані екземпляра і посилання на спільний тип. */
public class InventoryEntry {
    /** Ідентифікатор екземпляра. */
    private final int id;
    /** Кількість предметів. */
    private final int quantity;
    /** Спільний тип предмета. */
    private final ItemType type;

    /**
     * @param id ідентифікатор екземпляра
     * @param quantity кількість предметів
     * @param type спільний тип предмета
     */
    public InventoryEntry(int id, int quantity, ItemType type) {
        this.id = id;
        this.quantity = quantity;
        this.type = type;
    }

    /** Виводить повну інформацію про запис. */
    public void show() {
        type.display(id, quantity);
    }
}
