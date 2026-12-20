package ua.edu.gameinventory.builder;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Покроково створює персонажа разом із початковим інвентарем.
 */
public class GameCharacterBuilder {

    /** Ім'я персонажа. */
    private String name;

    /** Місткість інвентарю. */
    private int inventoryCapacity = 5;

    /** Початкові предмети персонажа. */
    private final List<Item> startingItems = new ArrayList<>();

    /**
     * Встановлює ім'я персонажа.
     *
     * @param name ім'я персонажа
     * @return поточний будівельник
     */
    public GameCharacterBuilder setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Встановлює місткість інвентарю.
     *
     * @param inventoryCapacity максимальна кількість предметів
     * @return поточний будівельник
     */
    public GameCharacterBuilder setInventoryCapacity(
            int inventoryCapacity
    ) {
        this.inventoryCapacity = inventoryCapacity;
        return this;
    }

    /**
     * Додає початковий предмет персонажа.
     *
     * @param item предмет
     * @return поточний будівельник
     */
    public GameCharacterBuilder addStartingItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException(
                    "Початковий предмет не може бути null"
            );
        }

        startingItems.add(item);
        return this;
    }

    /**
     * Створює налаштованого персонажа.
     *
     * @return готовий персонаж
     * @throws IllegalStateException якщо параметри некоректні
     */
    public GameCharacter build() {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException(
                    "Потрібно вказати ім'я персонажа"
            );
        }

        if (inventoryCapacity <= 0) {
            throw new IllegalStateException(
                    "Місткість інвентарю повинна бути більшою за нуль"
            );
        }

        if (startingItems.size() > inventoryCapacity) {
            throw new IllegalStateException(
                    "Початкових предметів більше, ніж місць в інвентарі"
            );
        }

        GameCharacter character =
                new GameCharacter(name, inventoryCapacity);

        for (Item item : startingItems) {
            character.getInventory().addItem(item);
        }

        return character;
    }
}
