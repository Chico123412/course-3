package ua.edu.gameinventory.composite;

import java.util.ArrayList;
import java.util.List;

/** Представляє складену групу предметів у дереві інвентарю. */
public class ItemGroup implements InventoryComponent {
    /** Назва групи. */
    private final String name;
    /** Дочірні компоненти групи. */
    private final List<InventoryComponent> children = new ArrayList<>();

    /** @param name назва групи */
    public ItemGroup(String name) {
        this.name = name;
    }

    /** @param component предмет або група */
    public void add(InventoryComponent component) {
        children.add(component);
    }

    /** @param component предмет або група */
    public void remove(InventoryComponent component) {
        children.remove(component);
    }

    /** @return сумарна вага групи */
    @Override
    public double getTotalWeight() {
        double total = 0.0;
        for (InventoryComponent child : children) {
            total += child.getTotalWeight();
        }
        return total;
    }

    /** @param indent відступ перед текстом */
    @Override
    public void show(String indent) {
        System.out.println(indent + "Група: " + name
                + ", загальна вага: " + getTotalWeight());
        for (InventoryComponent child : children) {
            child.show(indent + "  ");
        }
    }
}
