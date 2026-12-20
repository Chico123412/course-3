package ua.edu.gameinventory.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Виконує команди та зберігає історію для скасування.
 */
public class CommandManager {

    /** Історія виконаних команд. */
    private final Deque<InventoryCommand> history = new ArrayDeque<>();

    /**
     * Виконує команду та додає її до історії.
     *
     * @param command команда
     */
    public void executeCommand(InventoryCommand command) {
        command.execute();
        history.push(command);
    }

    /** Скасовує останню виконану команду. */
    public void undoLastCommand() {
        if (history.isEmpty()) {
            System.out.println("Команда: історія порожня");
            return;
        }

        history.pop().undo();
    }

    /**
     * Повертає кількість команд в історії.
     *
     * @return кількість команд
     */
    public int getHistorySize() {
        return history.size();
    }
}
