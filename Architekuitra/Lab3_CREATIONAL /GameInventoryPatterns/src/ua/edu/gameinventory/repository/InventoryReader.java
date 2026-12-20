package ua.edu.gameinventory.repository;

import ua.edu.gameinventory.model.Inventory;


public interface InventoryReader {

    Inventory findByCharacterName(String characterName);
}