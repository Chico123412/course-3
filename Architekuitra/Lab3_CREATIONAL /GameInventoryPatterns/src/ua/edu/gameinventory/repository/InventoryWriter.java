package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;

public interface InventoryWriter {


    void save(String characterName, Inventory inventory);
}