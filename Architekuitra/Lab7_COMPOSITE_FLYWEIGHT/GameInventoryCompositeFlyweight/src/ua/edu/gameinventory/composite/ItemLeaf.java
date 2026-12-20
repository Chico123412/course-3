package ua.edu.gameinventory.composite;

import ua.edu.gameinventory.model.Item;

/** Представляє окремий предмет як лист дерева інвентарю. */
public class ItemLeaf implements InventoryComponent {
    /** Предмет у листі. */
    private final Item item;

    /** @param item предмет */
    public ItemLeaf(Item item) {
        this.item = item;
    }

    /** @return вага предмета */
    @Override
    public double getTotalWeight() {
        return item.getWeight();
    }

    /** @param indent відступ перед текстом */
    @Override
    public void show(String indent) {
        System.out.println(indent + "Предмет: " + item.getName()
                + ", вага: " + item.getWeight());
    }
}
