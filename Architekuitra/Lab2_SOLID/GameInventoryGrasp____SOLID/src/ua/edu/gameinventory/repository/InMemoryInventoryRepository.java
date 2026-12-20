package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

import java.util.HashMap;
import java.util.Map;

/**
 * Зберігає інвентарі в оперативній пам'яті.
 *
 * Клас реалізує абстракцію InventoryRepository.
 * Його можна замінити іншим сховищем без зміни
 * сервісного шару.
 */
public class InMemoryInventoryRepository
        implements InventoryRepository {

    /**
     * Колекція збережених інвентарів.
     */
    private final Map<String, Inventory> storage =
            new HashMap<>();

    /**
     * Створює порожнє сховище інвентарів.
     */
    public InMemoryInventoryRepository() {
    }

    /**
     * Зберігає або оновлює інвентар персонажа.
     *
     * @param characterName ім'я персонажа
     * @param inventory інвентар персонажа
     */
    @Override
    public void save(
            String characterName,
            Inventory inventory
    ) {
        storage.put(characterName, inventory);

        System.out.println(
                "Інвентар персонажа \"" + characterName
                        + "\" збережено в пам'яті."
        );
    }

    /**
     * Шукає інвентар за іменем персонажа.
     *
     * @param characterName ім'я персонажа
     * @return знайдений інвентар або {@code null}
     */
    @Override
    public Inventory findByCharacterName(
            String characterName
    ) {
        return storage.get(characterName);
    }
}