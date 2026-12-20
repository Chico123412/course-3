package ua.course.rental;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryIntegrationTest {
    private Connection connection;
    private EquipmentRepository equipmentRepository;
    private RentalRepository rentalRepository;

    @BeforeEach
    void setUp() throws Exception {
        connection = Database.connect();
        equipmentRepository = new EquipmentRepository(connection);
        rentalRepository = new RentalRepository(connection);
        clearDatabase();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null && !connection.isClosed()) {
            clearDatabase();
            connection.close();
        }
    }

    @Test
    @DisplayName("Repository зберігає обладнання та повторно читає його з PostgreSQL")
    void createAndFindEquipment_returnsStoredValues_repositoryState() throws Exception {
        Equipment saved = equipmentRepository.create(new Equipment(0, "CAMERA-01", 25_000, 7));

        Equipment reloaded = equipmentRepository.findById(saved.id());

        assertNotNull(reloaded);
        assertTrue(saved.id() > 0);
        assertEquals(new Equipment(saved.id(), "CAMERA-01", 25_000, 7), reloaded);
    }

    @Test
    @DisplayName("Repository атомарно зберігає оренду та її позицію")
    void createAndFindRental_returnsOrderWithItem_repositoryState() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "DRILL-01", 5_000, 10));
        RentalOrder order = activeOrder("RENT-REPO-01", equipment, 2, 3, 30_000, 4_500);

        RentalOrder saved = rentalRepository.create(order);
        RentalOrder reloaded = rentalRepository.findById(saved.id());

        assertNotNull(reloaded);
        assertTrue(reloaded.id() > 0);
        assertTrue(reloaded.item().id() > 0);
        assertEquals("RENT-REPO-01", reloaded.reference());
        assertEquals(equipment.id(), reloaded.item().equipmentId());
        assertEquals(2, reloaded.item().quantity());
        assertEquals(5_000, reloaded.item().dailyRate());
        assertEquals(30_000, reloaded.total());
        assertEquals(4_500, reloaded.deposit());
        assertEquals(RentalStatus.Active, reloaded.status());
    }

    @Test
    @DisplayName("Оновлення обладнання зберігається у фактичному стані БД")
    void updateEquipment_changesStoredValues() throws Exception {
        Equipment saved = equipmentRepository.create(new Equipment(0, "LIGHT-01", 3_000, 4));

        equipmentRepository.update(new Equipment(saved.id(), "LIGHT-PRO", 4_500, 9));
        Equipment reloaded = equipmentRepository.findById(saved.id());

        assertEquals(new Equipment(saved.id(), "LIGHT-PRO", 4_500, 9), reloaded);
    }

    @Test
    @DisplayName("Видалення оренди каскадно видаляє її позицію")
    void deleteRental_removesOrderAndItem() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "MIC-01", 2_000, 5));
        RentalOrder saved = rentalRepository.create(activeOrder("RENT-DELETE-01", equipment, 1, 2, 4_000, 600));

        rentalRepository.delete(saved.id());

        assertNull(rentalRepository.findById(saved.id()));
        try (var query = connection.prepareStatement("SELECT COUNT(*) FROM rental_items WHERE rental_id=?")) {
            query.setLong(1, saved.id());
            try (var result = query.executeQuery()) {
                result.next();
                assertEquals(0, result.getInt(1));
            }
        }
    }

    private RentalOrder activeOrder(String reference, Equipment equipment, int quantity, int days,
                                    long total, long deposit) {
        return new RentalOrder(0, reference, days, false, total, 0, deposit, RentalStatus.Active,
                new RentalItem(0, equipment.id(), quantity, equipment.dailyRate()));
    }

    private void clearDatabase() throws Exception {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM rentals");
            statement.executeUpdate("DELETE FROM equipment");
        }
    }
}
