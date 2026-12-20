package ua.edu.gameinventory.visitor;
import ua.edu.gameinventory.model.*;
/** Виносить формування спеціалізованого опису за межі класів предметів. */
public class DescriptionVisitor implements ItemVisitor {
    /** Створює відвідувача предметів. */
    public DescriptionVisitor() { }
    /** @param weapon зброя */
    @Override
    public void visit(Weapon weapon) {
        System.out.println("Зброя: " + weapon.getName() + ", шкода: " + weapon.getDamage());
    }
    /** @param armor броня */
    @Override
    public void visit(Armor armor) {
        System.out.println("Броня: " + armor.getName() + ", захист: " + armor.getDefense());
    }
    /** @param consumable витратний предмет */
    @Override
    public void visit(Consumable consumable) {
        System.out.println("Зілля: " + consumable.getName()
                + ", лікування: " + consumable.getHealthRestore());
    }
}
