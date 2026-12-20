package ua.edu.gameinventory.visitor;
import ua.edu.gameinventory.model.*;
/** Обчислює умовну ігрову вартість предметів окремою операцією Visitor. */
public class ValueVisitor implements ItemVisitor {
    /** Створює відвідувача предметів. */
    public ValueVisitor() { }
    /** Накопичена вартість відвіданих предметів. */
    private int total;
    /** @param weapon зброя */
    @Override
    public void visit(Weapon weapon) {
        total += weapon.getDamage() * 10;
    }
    /** @param armor броня */
    @Override
    public void visit(Armor armor) {
        total += armor.getDefense() * 8;
    }
    /** @param consumable витратний предмет */
    @Override
    public void visit(Consumable consumable) {
        total += consumable.getHealthRestore() * 2;
    }
    /** Повертає накопичену вартість.
     * @return сумарна умовна вартість */
    public int getTotal() { return total; }
    /** Обнуляє накопичений результат перед новим обходом. */
    public void reset() { total = 0; }
}
