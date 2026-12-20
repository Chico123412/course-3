package lab14;

import java.nio.file.Path;
import lab14.data.JsonInventoryStore;
import lab14.service.InventoryService;
import lab14.ui.InventoryConsole;

/** Точка запуску та зв'язування залежностей. */
public class Main {
    public static void main(String[] args) {
        var store = new JsonInventoryStore(Path.of("inventory.json"));
        var service = new InventoryService(store);
        new InventoryConsole(service).run();
    }
}
