package ua.edu.gameinventory.template;
import java.util.List;
import ua.edu.gameinventory.model.Item;
/** Реалізує короткі кроки виведення спільного алгоритму звіту. */
public class CompactInventoryReport extends InventoryReport {
    /** Створює короткий звіт. */
    public CompactInventoryReport() { }
    /** Виводить короткий заголовок. */
    @Override
    protected void printHeader() {
        System.out.println("Короткий звіт:");
    }
    /** @param items предмети звіту */
    @Override
    protected void printItems(List<Item> items) {
        for (Item item : items) { System.out.println(item.getName()); }
    }
}
