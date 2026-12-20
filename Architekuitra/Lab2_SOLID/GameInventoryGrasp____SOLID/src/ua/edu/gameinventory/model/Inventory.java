package ua.edu.gameinventory.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляє інвентар ігрового персонажа.
 * Зберігає предмети, контролює місткість інвентарю
 * та виконує операції додавання, пошуку й видалення.
 *
 * Клас реалізує принцип GRASP Information Expert,
 * оскільки сам володіє інформацією про предмети
 * та виконує пов'язані з ними операції.
 */
public class Inventory {

    /**
     * Список предметів, які знаходяться в інвентарі.
     */
    private final List<Item> items;

    /**
     * Максимальна кількість предметів в інвентарі.
     */
    private final int capacity;

    /**
     * Створює порожній інвентар із заданою місткістю.
     *
     * @param capacity максимальна кількість предметів
     * @throws IllegalArgumentException якщо місткість
     *                                  менша або дорівнює нулю
     */
    public Inventory(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Місткість інвентарю повинна бути більшою за нуль"
            );
        }

        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    /**
     * Додає предмет до інвентарю, якщо в ньому є вільне місце.
     *
     * @param item предмет, який потрібно додати
     * @return {@code true}, якщо предмет додано;
     *         {@code false}, якщо інвентар заповнений
     */
    public boolean addItem(Item item) {
        if (isFull()) {
            System.out.println(
                    "Неможливо додати \"" + item.getName()
                            + "\": інвентар заповнений."
            );
            return false;
        }

        items.add(item);

        System.out.println(
                "Предмет \"" + item.getName()
                        + "\" додано до інвентарю."
        );

        return true;
    }

    /**
     * Видаляє предмет з інвентарю за його назвою.
     * Пошук не залежить від регістру символів.
     *
     * @param itemName назва предмета
     * @return видалений предмет або {@code null},
     *         якщо предмет не знайдено
     */
    public Item removeItem(String itemName) {
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);

            if (item.getName().equalsIgnoreCase(itemName)) {
                items.remove(i);

                System.out.println(
                        "Предмет \"" + item.getName()
                                + "\" видалено з інвентарю."
                );

                return item;
            }
        }

        System.out.println(
                "Предмет \"" + itemName + "\" не знайдено."
        );

        return null;
    }

    /**
     * Шукає предмет в інвентарі за його назвою.
     * Пошук не залежить від регістру символів.
     *
     * @param itemName назва предмета
     * @return знайдений предмет або {@code null},
     *         якщо предмет відсутній
     */
    public Item findItem(String itemName) {
        for (Item item : items) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }

        return null;
    }

    /**
     * Перевіряє, чи заповнений інвентар.
     *
     * @return {@code true}, якщо вільних місць немає;
     *         інакше {@code false}
     */
    public boolean isFull() {
        return items.size() >= capacity;
    }

    /**
     * Повертає поточну кількість предметів.
     *
     * @return кількість предметів в інвентарі
     */
    public int getItemCount() {
        return items.size();
    }

    /**
     * Повертає максимальну місткість інвентарю.
     *
     * @return максимальна кількість предметів
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Обчислює сумарну вагу всіх предметів.
     *
     * @return загальна вага предметів
     */
    public double getTotalWeight() {
        double totalWeight = 0;

        for (Item item : items) {
            totalWeight += item.getWeight();
        }

        return totalWeight;
    }

    /**
     * Повертає незмінювану копію списку предметів.
     * Зовнішні класи не можуть напряму змінити
     * внутрішній список інвентарю.
     *
     * @return незмінювана копія списку предметів
     */
    public List<Item> getItems() {
        return List.copyOf(items);
    }

    /**
     * Виводить у консоль вміст інвентарю,
     * кількість зайнятих місць і загальну вагу.
     */
    public void showItems() {
        System.out.println("\nВміст інвентарю:");

        if (items.isEmpty()) {
            System.out.println("Інвентар порожній.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            System.out.println(
                    (i + 1) + ". " + items.get(i)
            );
        }

        System.out.println(
                "Зайнято місць: " + items.size()
                        + "/" + capacity
        );

        System.out.println(
                "Загальна вага: " + getTotalWeight()
        );
    }
}