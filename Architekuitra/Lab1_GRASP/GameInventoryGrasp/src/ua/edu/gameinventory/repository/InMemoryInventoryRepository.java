package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

import java.util.HashMap;
import java.util.Map;

/**
 * Реалізація сховища, яка зберігає інвентарі
 * в оперативній пам'яті під час роботи програми.
 *
 * Клас є прикладом GRASP Pure Fabrication,
 * оскільки введений для виконання технічного
 * завдання збереження даних.
 */
public class InMemoryInventoryRepository
        implements InventoryRepository {

    /**
     * Колекція збережених інвентарів.
     * Ключем є ім'я персонажа, значенням — його інвентар.
     */
    private final Map<String, Inventory> storage =
            new HashMap<>();

    /**
     * Створює порожнє сховище інвентарів
     * в оперативній пам'яті.
     */
    public InMemoryInventoryRepository() {
    }

    /**
     * Зберігає або оновлює інвентар персонажа
     * в оперативній пам'яті.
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
     * Повертає інвентар, збережений
     * для заданого персонажа.
     *
     * @param characterName ім'я персонажа
     * @return знайдений інвентар або {@code null},
     *         якщо запис відсутній
     */
    @Override
    public Inventory findByCharacterName(
            String characterName
    ) {
        return storage.get(characterName);
    }
}