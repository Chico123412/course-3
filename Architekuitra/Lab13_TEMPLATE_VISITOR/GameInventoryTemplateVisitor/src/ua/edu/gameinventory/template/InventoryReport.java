package ua.edu.gameinventory.template;
import java.util.List;
import java.util.Objects;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
/** Задає незмінний порядок формування звіту через Template Method. */
public abstract class InventoryReport {
    /** Забороняє пряме створення базового звіту. */
    protected InventoryReport() { }
    /** Формує звіт за спільним алгоритмом.
     * @param inventory інвентар */
    public final void generate(Inventory inventory) {
        Objects.requireNonNull(inventory, "Інвентар не задано");
        List<Item> items = inventory.getItems();
        printHeader();
        printItems(items);
        printSummary(items);
        printFooter();
    }
    /** Виводить заголовок конкретного звіту. */
    protected abstract void printHeader();
    /** Виводить предмети звіту.
     * @param items предмети для звіту */
    protected abstract void printItems(List<Item> items);
    /** Виводить спільний підсумок.
     * @param items предмети звіту */
    protected void printSummary(List<Item> items) {
        double weight = 0;
        for (Item item : items) { weight += item.getWeight(); }
        System.out.println("Кількість: " + items.size() + ", вага: " + weight);
    }
    /** Завершальний крок, який нащадки можуть перевизначити. */
    protected void printFooter() {
        System.out.println("Звіт завершено");
    }
}
