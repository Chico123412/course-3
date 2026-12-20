package ua.edu.gameinventory.adapter;

/**
 * Представляє предмет зі старої зовнішньої системи.
 */
public class LegacyGameItem {

    /** Назва предмета у старій системі. */
    private final String title;

    /** Маса предмета. */
    private final double mass;

    /** Опис предмета. */
    private final String details;

    /** Сила предмета. */
    private final int power;

    /**
     * Створює предмет старого формату.
     *
     * @param title назва
     * @param mass маса
     * @param details опис
     * @param power сила
     */
    public LegacyGameItem(
            String title,
            double mass,
            String details,
            int power
    ) {
        this.title = title;
        this.mass = mass;
        this.details = details;
        this.power = power;
    }

    /** @return назва старого предмета */
    public String readTitle() {
        return title;
    }

    /** @return маса старого предмета */
    public double readMass() {
        return mass;
    }

    /** @return опис старого предмета */
    public String readDetails() {
        return details;
    }

    /** @return сила старого предмета */
    public int readPower() {
        return power;
    }

    /** Виводить використання предмета старою системою. */
    public void activate() {
        System.out.println(
                "Активовано старий предмет \"" + title
                        + "\". Сила: " + power
        );
    }
}
