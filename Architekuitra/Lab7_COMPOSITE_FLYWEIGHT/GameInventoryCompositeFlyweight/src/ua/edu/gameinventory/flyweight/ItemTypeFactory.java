package ua.edu.gameinventory.flyweight;

import java.util.HashMap;
import java.util.Map;

/** Створює та повторно використовує спільні типи предметів. */
public class ItemTypeFactory {
    /** Кеш створених типів. */
    private final Map<String, ItemType> types = new HashMap<>();

    /**
     * @param name назва типу
     * @param description опис типу
     * @param icon позначення графічного ресурсу
     * @return спільний об'єкт типу
     */
    public ItemType getType(String name, String description, String icon) {
        String key = name + "|" + description + "|" + icon;
        return types.computeIfAbsent(
                key,
                ignored -> new ItemType(name, description, icon)
        );
    }

    /** @return кількість типів у кеші */
    public int getCreatedTypeCount() {
        return types.size();
    }
}
