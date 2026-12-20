package ua.edu.gameinventory.visitor;
import ua.edu.gameinventory.model.*;
/** Визначає окремі операції відвідування кожного типу предмета. */
public interface ItemVisitor {
    /** Обробляє зброю.
     * @param weapon зброя */
    void visit(Weapon weapon);
    /** Обробляє броню.
     * @param armor броня */
    void visit(Armor armor);
    /** Обробляє витратний предмет.
     * @param consumable витратний предмет */
    void visit(Consumable consumable);
}
