package ua.edu.gameinventory.template;
import java.util.List;
import ua.edu.gameinventory.model.Item;
/** Реалізує детальні кроки спільного алгоритму звіту. */
public class DetailedInventoryReport extends InventoryReport {
    /** Створює детальний звіт. */
    public DetailedInventoryReport() { }
    /** Виводить детальний заголовок. */
    @Override
    protected void printHeader() {
        System.out.println("Детальний звіт:");
    }
    /** @param items предмети звіту */
    @Override
    protected void printItems(List<Item> items) {
        for (Item item : items) { System.out.println(item); }
    }
    /** Додає завершальне повідомлення детального звіту. */
    @Override
    protected void printFooter() {
        System.out.println("Детальний звіт завершено");
    }
}
