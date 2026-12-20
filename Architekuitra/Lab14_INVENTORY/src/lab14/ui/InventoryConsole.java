package lab14.ui;

import java.io.IOException;
import java.util.Scanner;
import lab14.service.InventoryService;

public final class InventoryConsole {
    private final InventoryService service;

    public InventoryConsole(InventoryService service) { this.service = service; }

    public void run() {
        System.out.println("ЛР №14 — Інвентар персонажа");
        System.out.println("Команди: show, take ID, equip ID, drink ID, drop ID, exit");
        try {
            show();
        } catch (IOException ex) {
            System.out.println("Помилка сховища: " + ex.getMessage());
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            while (scanner.hasNextLine()) {
                String command = scanner.nextLine().strip();
                if (command.equals("exit")) return;
                if (command.isEmpty()) continue;
                try {
                    if (command.equals("show")) {
                        show();
                    } else {
                        String[] parts = command.split("\\s+");
                        if (parts.length != 2) throw new IllegalArgumentException("Введіть команду та ID предмета.");
                        service.act(parts[0], parts[1]);
                        System.out.println("Виконано: " + command);
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Відмова: " + ex.getMessage());
                } catch (IOException ex) {
                    System.out.println("Помилка сховища: " + ex.getMessage());
                }
            }
        }
    }

    private void show() throws IOException {
        var view = service.show();
        System.out.println("Здоров'я: " + view.health() + "/100; місткість: " + view.capacity()
                + "; екіпіровано: " + (view.equipped().isEmpty() ? "нічого" : view.equipped()));
        for (var item : view.items()) {
            System.out.println(item.id() + " — " + item.name() + " × " + item.count());
        }
    }
}
