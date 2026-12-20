package ua.edu.gameinventory.config;

/**
 * Зберігає спільні налаштування гри.
 *
 * Клас реалізує шаблон Singleton: у програмі існує
 * лише один екземпляр налаштувань, доступний через
 * метод {@link #getInstance()}.
 */
public final class GameSettings {

    /** Єдиний екземпляр налаштувань гри. */
    private static final GameSettings INSTANCE = new GameSettings();

    /** Поточний рівень складності. */
    private String difficulty;

    /** Гучність звуку у відсотках. */
    private int soundVolume;

    /**
     * Створює початкові налаштування.
     * Приватний конструктор забороняє створення
     * екземплярів класу за допомогою оператора new.
     */
    private GameSettings() {
        difficulty = "Нормальна";
        soundVolume = 70;
    }

    /**
     * Повертає єдиний екземпляр налаштувань.
     *
     * @return спільний об'єкт налаштувань гри
     */
    public static GameSettings getInstance() {
        return INSTANCE;
    }

    /**
     * Повертає рівень складності.
     *
     * @return поточний рівень складності
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * Встановлює рівень складності.
     *
     * @param difficulty новий рівень складності
     */
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    /**
     * Повертає гучність звуку.
     *
     * @return гучність від 0 до 100
     */
    public int getSoundVolume() {
        return soundVolume;
    }

    /**
     * Встановлює гучність звуку.
     *
     * @param soundVolume нове значення від 0 до 100
     * @throws IllegalArgumentException якщо значення
     *                                  виходить за межі 0–100
     */
    public void setSoundVolume(int soundVolume) {
        if (soundVolume < 0 || soundVolume > 100) {
            throw new IllegalArgumentException(
                    "Гучність повинна бути від 0 до 100"
            );
        }

        this.soundVolume = soundVolume;
    }

    /** Виводить поточні налаштування в консоль. */
    public void showSettings() {
        System.out.println("Складність: " + difficulty);
        System.out.println("Гучність: " + soundVolume + "%");
    }
}
