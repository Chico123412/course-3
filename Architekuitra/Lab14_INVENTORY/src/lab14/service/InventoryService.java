package lab14.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import lab14.data.JsonInventoryStore;
import lab14.data.JsonInventoryStore.SavedInventory;

public final class InventoryService {
    public record ItemView(String id, String name, int count) {}
    public record InventoryView(int health, String equipped, int capacity, List<ItemView> items) {}

    private static final List<Item> CATALOG = List.of(
            new Item("sword", "Меч", Item.Kind.WEAPON, 0),
            new Item("potion", "Зілля", Item.Kind.POTION, 35),
            new Item("shield", "Щит", Item.Kind.ARMOR, 0));
    private final JsonInventoryStore store;

    public InventoryService(JsonInventoryStore store) { this.store = store; }

    public InventoryView show() throws IOException {
        Hero hero = loadHero();
        var inventory = hero.inventory();
        return new InventoryView(hero.health(), inventory.equipped(), Inventory.CAPACITY,
                CATALOG.stream().map(item -> new ItemView(item.id(), item.name(), inventory.count(item))).toList());
    }

    public void act(String action, String id) throws IOException {
        Item item = CATALOG.stream().filter(candidate -> candidate.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Невідомий предмет: " + id));
        Hero hero = loadHero();
        switch (action) {
            case "take" -> hero.inventory().take(item);
            case "equip" -> hero.equip(item);
            case "drink" -> hero.drink(item);
            case "drop" -> hero.inventory().drop(item);
            default -> throw new IllegalArgumentException("Невідома команда: " + action);
        }
        store.save(new SavedInventory(hero.health(), hero.inventory().equipped(), hero.inventory().quantities()));
    }

    private Hero loadHero() throws IOException {
        var state = store.load();
        return new Hero(state.health(), new Inventory(state.quantities(), state.equipped()));
    }
}
