package ua.edu.gameinventory;

import ua.edu.gameinventory.chain.AccessHandler;
import ua.edu.gameinventory.chain.ApprovalHandler;
import ua.edu.gameinventory.chain.InventoryRequest;
import ua.edu.gameinventory.chain.InventoryStateHandler;
import ua.edu.gameinventory.chain.RequestDataHandler;
import ua.edu.gameinventory.chain.RequestHandler;
import ua.edu.gameinventory.command.AddItemCommand;
import ua.edu.gameinventory.command.CommandManager;
import ua.edu.gameinventory.command.RemoveItemCommand;
import ua.edu.gameinventory.model.GameCharacter;
import ua.edu.gameinventory.model.Item;
import ua.edu.gameinventory.model.Weapon;

/**
 * Демонструє Chain of Responsibility та Command.
 */
public class Main {

    /** Забороняє створення екземплярів службового класу. */
    private Main() {
    }

    /**
     * Запускає демонстрацію поведінкових шаблонів.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        GameCharacter character = new GameCharacter("Геральт", 5);
        Item sword = new Weapon(
                "Срібний меч",
                3.5,
                "Меч проти чудовиськ",
                45
        );
        RequestHandler chain = createHandlerChain();
        CommandManager manager = new CommandManager();

        System.out.println("=== ЛАБОРАТОРНА №9 ===");
        demonstrateApprovedAdd(chain, manager, character, sword);
        demonstrateRejectedRemove(chain, character, sword);
        demonstrateCommandAndUndo(chain, manager, character, sword);
        System.out.println("\n=== ДЕМОНСТРАЦІЮ ЗАВЕРШЕНО ===");
    }

    /**
     * Створює послідовність обробників.
     *
     * @return перший обробник ланцюжка
     */
    private static RequestHandler createHandlerChain() {
        RequestHandler data = new RequestDataHandler();
        RequestHandler access = new AccessHandler();
        RequestHandler state = new InventoryStateHandler();
        RequestHandler approval = new ApprovalHandler();

        data.setNext(access).setNext(state).setNext(approval);
        return data;
    }

    /**
     * Демонструє успішний запит і команду додавання.
     *
     * @param chain ланцюжок обробників
     * @param manager менеджер команд
     * @param character персонаж
     * @param item предмет
     */
    private static void demonstrateApprovedAdd(
            RequestHandler chain,
            CommandManager manager,
            GameCharacter character,
            Item item
    ) {
        System.out.println("\n--- CHAIN: УСПІШНЕ ДОДАВАННЯ ---");
        InventoryRequest request = new InventoryRequest(
                character,
                item,
                InventoryRequest.Action.ADD,
                "PLAYER"
        );

        if (chain.handle(request)) {
            manager.executeCommand(new AddItemCommand(
                    character.getInventory(), item
            ));
        }

        character.getInventory().showItems();
    }

    /**
     * Демонструє зупинку ланцюжка через відсутність прав.
     *
     * @param chain ланцюжок обробників
     * @param character персонаж
     * @param item предмет
     */
    private static void demonstrateRejectedRemove(
            RequestHandler chain,
            GameCharacter character,
            Item item
    ) {
        System.out.println("\n--- CHAIN: ВІДМОВА У ВИДАЛЕННІ ---");
        InventoryRequest request = new InventoryRequest(
                character,
                item,
                InventoryRequest.Action.REMOVE,
                "PLAYER"
        );

        boolean approved = chain.handle(request);
        System.out.println("Запит виконано: " + approved);
    }

    /**
     * Демонструє команду видалення та її скасування.
     *
     * @param chain ланцюжок обробників
     * @param manager менеджер команд
     * @param character персонаж
     * @param item предмет
     */
    private static void demonstrateCommandAndUndo(
            RequestHandler chain,
            CommandManager manager,
            GameCharacter character,
            Item item
    ) {
        System.out.println("\n--- COMMAND: ВИДАЛЕННЯ І СКАСУВАННЯ ---");
        InventoryRequest request = new InventoryRequest(
                character,
                item,
                InventoryRequest.Action.REMOVE,
                "ADMIN"
        );

        if (chain.handle(request)) {
            manager.executeCommand(new RemoveItemCommand(
                    character.getInventory(), item.getName()
            ));
        }

        character.getInventory().showItems();
        System.out.println("Скасування останньої команди:");
        manager.undoLastCommand();
        character.getInventory().showItems();
    }
}
