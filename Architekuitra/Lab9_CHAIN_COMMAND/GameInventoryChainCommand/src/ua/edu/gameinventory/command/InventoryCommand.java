package ua.edu.gameinventory.command;

/**
 * Описує команду над інвентарем із можливістю скасування.
 */
public interface InventoryCommand {

    /** Виконує команду. */
    void execute();

    /** Скасовує результат команди. */
    void undo();
}
