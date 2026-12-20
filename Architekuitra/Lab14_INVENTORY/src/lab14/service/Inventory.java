package lab14.service;

import java.util.LinkedHashMap;
import java.util.Map;

final class Inventory {
    static final int CAPACITY = 4;
    private final Map<String, Integer> quantities;
    private String equipped;

    Inventory(Map<String, Integer> quantities, String equipped) {
        this.quantities = new LinkedHashMap<>(quantities);
        this.equipped = equipped;
    }

    void take(Item item) {
        if (quantities.values().stream().mapToInt(Integer::intValue).sum() >= CAPACITY) {
            throw new IllegalArgumentException("Інвентар повний.");
        }
        quantities.merge(item.id(), 1, Integer::sum);
    }

    void requireOwned(Item item) {
        if (count(item) == 0) throw new IllegalArgumentException("Предмета немає в інвентарі.");
    }

    void drop(Item item) {
        requireOwned(item);
        if (item.id().equals(equipped) && count(item) == 1) {
            throw new IllegalArgumentException("Не можна викинути екіпіровану зброю.");
        }
        consume(item);
    }

    void consume(Item item) {
        int remaining = count(item) - 1;
        if (remaining == 0) quantities.remove(item.id());
        else quantities.put(item.id(), remaining);
    }

    int count(Item item) { return quantities.getOrDefault(item.id(), 0); }
    void equip(Item item) { equipped = item.id(); }
    String equipped() { return equipped; }
    Map<String, Integer> quantities() { return Map.copyOf(quantities); }
}
