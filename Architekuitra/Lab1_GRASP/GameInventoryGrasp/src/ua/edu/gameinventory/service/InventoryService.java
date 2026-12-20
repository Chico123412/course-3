package ua.edu.gameinventory.service;

import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Inventory;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.repository.InventoryRepository;

/**
 * Координує основні операції з інвентарем персонажа.
 *
 * Клас виступає посередником між контролером,
 * моделлю предметної області та сховищем.
 * Реалізує принцип GRASP Indirection.
 */
public class InventoryService {

    /**
     * Сховище, через яке сервіс працює
     * зі збереженими інвентарями.
     */
    private final InventoryRepository repository;

    /**
     * Створює сервіс із заданою реалізацією сховища.
     *
     * @param repository сховище інвентарів
     */
    public InventoryService(
            InventoryRepository repository
    ) {
        this.repository = repository;
    }

    /**
     * Додає предмет до інвентарю персонажа.
     *
     * @param character персонаж
     * @param item предмет для додавання
     * @return {@code true}, якщо предмет додано;
     *         інакше {@code false}
     */
    public boolean addItem(
            GameCharacter character,
            Item item
    ) {
        return character.getInventory().addItem(item);
    }

    /**
     * Видаляє предмет з інвентарю персонажа.
     *
     * @param character персонаж
     * @param itemName назва предмета
     * @return видалений предмет або {@code null},
     *         якщо предмет не знайдено
     */
    public Item removeItem(
            GameCharacter character,
            String itemName
    ) {
        return character.getInventory().removeItem(itemName);
    }

    /**
     * Використовує предмет з інвентарю персонажа.
     *
     * @param character персонаж
     * @param itemName назва предмета
     */
    public void useItem(
            GameCharacter character,
            String itemName
    ) {
        character.useItem(itemName);
    }

    /**
     * Виводить у консоль інвентар персонажа.
     *
     * @param character персонаж
     */
    public void showInventory(GameCharacter character) {
        character.getInventory().showItems();
    }

    /**
     * Передає інвентар персонажа до сховища.
     *
     * @param character персонаж, інвентар якого
     *                  потрібно зберегти
     */
    public void saveInventory(GameCharacter character) {
        repository.save(
                character.getName(),
                character.getInventory()
        );
    }

    /**
     * Знаходить і виводить збережений інвентар персонажа.
     *
     * @param characterName ім'я персонажа
     */
    public void showSavedInventory(String characterName) {
        Inventory inventory =
                repository.findByCharacterName(characterName);

        if (inventory == null) {
            System.out.println(
                    "Збережений інвентар персонажа \""
                            + characterName + "\" не знайдено."
            );
            return;
        }

        System.out.println(
                "\nЗбережений інвентар персонажа \""
                        + characterName + "\":"
        );

        inventory.showItems();
    }
}