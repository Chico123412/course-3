package lab14.data;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.regex.Pattern;

/** Зберігає стан у JSON зі сталою схемою каталогу MVP. */
public final class JsonInventoryStore {
    public record SavedInventory(int health, String equipped, Map<String, Integer> quantities) {}

    private static final Pattern FORMAT = Pattern.compile(
            "\\{\\s*\"health\"\\s*:\\s*(\\d{1,3})\\s*,\\s*\"equipped\"\\s*:\\s*\"(|sword)\"\\s*,"
            + "\\s*\"sword\"\\s*:\\s*([0-4])\\s*,\\s*\"potion\"\\s*:\\s*([0-4])\\s*,"
            + "\\s*\"shield\"\\s*:\\s*([0-4])\\s*\\}");

    private final Path path;

    public JsonInventoryStore(Path path) { this.path = path.toAbsolutePath(); }

    public SavedInventory load() throws IOException {
        if (Files.notExists(path)) {
            var initial = new SavedInventory(65, "", Map.of("sword", 1, "potion", 1));
            save(initial);
            return initial;
        }
        var match = FORMAT.matcher(Files.readString(path).strip());
        if (!match.matches()) throw new IOException("Неправильний формат інвентарю.");
        int health = Integer.parseInt(match.group(1));
        int swords = Integer.parseInt(match.group(3));
        int potions = Integer.parseInt(match.group(4));
        int shields = Integer.parseInt(match.group(5));
        String equipped = match.group(2);
        if (health > 100 || swords + potions + shields > 4 || (swords == 0 && !equipped.isEmpty())) {
            throw new IOException("Некоректний збережений стан.");
        }
        return new SavedInventory(health, equipped, Map.of("sword", swords, "potion", potions, "shield", shields));
    }

    public void save(SavedInventory state) throws IOException {
        String json = """
                {
                  "health": %d,
                  "equipped": "%s",
                  "sword": %d,
                  "potion": %d,
                  "shield": %d
                }
                """.formatted(state.health(), state.equipped(), state.quantities().getOrDefault("sword", 0),
                state.quantities().getOrDefault("potion", 0), state.quantities().getOrDefault("shield", 0));
        Path temporary = Files.createTempFile(path.getParent(), "inventory-", ".tmp");
        try {
            Files.writeString(temporary, json);
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
