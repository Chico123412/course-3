package ua.edu.gameinventory.config;


public final class GameSettings {

    private static final GameSettings INSTANCE = new GameSettings();

    private String difficulty;

    private int soundVolume;


    private GameSettings() {
        difficulty = "Нормальна";
        soundVolume = 70;
    }


    public static GameSettings getInstance() {
        return INSTANCE;
    }


    public String getDifficulty() {
        return difficulty;
    }


    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }


    public int getSoundVolume() {
        return soundVolume;
    }


    public void setSoundVolume(int soundVolume) {
        if (soundVolume < 0 || soundVolume > 100) {
            throw new IllegalArgumentException(
                    "Гучність повинна бути від 0 до 100"
            );
        }

        this.soundVolume = soundVolume;
    }

    public void showSettings() {
        System.out.println("Складність: " + difficulty);
        System.out.println("Гучність: " + soundVolume + "%");
    }
}
