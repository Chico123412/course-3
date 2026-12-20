package ua.edu.gameinventory.composite;

/** Описує спільні операції окремих предметів і груп предметів. */
public interface InventoryComponent {
    /** @return повна вага компонента */
    double getTotalWeight();

    /** @param indent відступ перед текстом */
    void show(String indent);
}
