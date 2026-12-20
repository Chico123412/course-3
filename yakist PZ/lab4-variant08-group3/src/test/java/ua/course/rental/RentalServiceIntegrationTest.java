package ua.course.rental;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RentalServiceIntegrationTest {
    private RentalPolicy policy;

    private Connection connection;
    private EquipmentRepository equipmentRepository;
    private RentalRepository rentalRepository;
    private RentalService service;

    @BeforeEach
    void setUp() throws Exception {
        policy = mock(RentalPolicy.class);
        connection = Database.connect();
        equipmentRepository = new EquipmentRepository(connection);
        rentalRepository = new RentalRepository(connection);
        service = new RentalService(equipmentRepository, rentalRepository, policy);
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
    @DisplayName("Service створює активну оренду з 15% заставою")
    void rentAllowedEquipment_createsActiveRental_serviceState() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "CAMERA-SERVICE", 10_000, 8));
        when(policy.isAllowed(equipment, 2, 13)).thenReturn(true);

        RentalOrder returned = service.rent(new RentalRequest("RENT-SERVICE-OK", equipment.id(), 2, 13, false));
        RentalOrder stored = rentalRepository.findById(returned.id());

        assertNotNull(stored);
        assertEquals(260_000, stored.total());
        assertEquals(39_000, stored.deposit());
        assertEquals(RentalStatus.Active, stored.status());
        assertEquals(2, stored.item().quantity());
        assertEquals(10_000, stored.item().dailyRate());
        verify(policy, times(1)).isAllowed(equipment, 2, 13);
    }

    @Test
    @DisplayName("Service відхиляє кількість понад залишок і не змінює БД")
    void insufficientStock_rejectsWithoutCreatingRental_serviceState() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "CAMERA-LOW-STOCK", 10_000, 1));

        assertThrows(RentalRejectedException.class,
                () -> service.rent(new RentalRequest("RENT-NO-STOCK", equipment.id(), 2, 2, false)));

        assertEquals(0, rentalCount());
        verifyNoInteractions(policy);
    }

    @Test
    @DisplayName("Персональне правило застосовує 30% застави від 14 днів")
    void fourteenDays_appliesThirtyPercentDeposit() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "PROJECTOR-14", 10_000, 5));
        when(policy.isAllowed(equipment, 1, 14)).thenReturn(true);

        RentalOrder returned = service.rent(new RentalRequest("RENT-14-DAYS", equipment.id(), 1, 14, true));
        RentalOrder stored = rentalRepository.findById(returned.id());

        assertEquals(140_000, stored.total());
        assertEquals(42_000, stored.deposit());
        assertTrue(stored.premium());
        verify(policy, times(1)).isAllowed(equipment, 1, 14);
    }

    @Test
    @DisplayName("Персональне правило обмежує заставу двома тисячами гривень")
    void largeRental_capsDepositAtTwoHundredThousandKopiykas() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "PRO-CAMERA", 100_000, 20));
        when(policy.isAllowed(equipment, 10, 20)).thenReturn(true);

        RentalOrder returned = service.rent(new RentalRequest("RENT-DEPOSIT-CAP", equipment.id(), 10, 20, false));
        RentalOrder stored = rentalRepository.findById(returned.id());

        assertEquals(20_000_000, stored.total());
        assertEquals(200_000, stored.deposit());
    }

    @Test
    @DisplayName("Відмова зовнішньої політики не створює запис у БД")
    void policyDenial_doesNotCreateRental() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "BLOCKED-ITEM", 8_000, 4));
        when(policy.isAllowed(equipment, 1, 5)).thenReturn(false);

        assertThrows(RentalRejectedException.class,
                () -> service.rent(new RentalRequest("RENT-POLICY-DENIED", equipment.id(), 1, 5, false)));

        assertEquals(0, rentalCount());
        verify(policy, times(1)).isAllowed(equipment, 1, 5);
    }

    @Test
    @DisplayName("Повернення змінює статус у БД і зберігає історичну заставу")
    void returnRental_changesStatusAndKeepsDeposit() throws Exception {
        Equipment equipment = equipmentRepository.create(new Equipment(0, "RETURNABLE-ITEM", 12_000, 3));
        when(policy.isAllowed(equipment, 1, 14)).thenReturn(true);
        RentalOrder created = service.rent(new RentalRequest("RENT-RETURN", equipment.id(), 1, 14, false));

        RentalOrder returned = service.returnRental(created.id());
        RentalOrder stored = rentalRepository.findById(created.id());

        assertEquals(RentalStatus.Returned, returned.status());
        assertEquals(RentalStatus.Returned, stored.status());
        assertEquals(created.total(), stored.total());
        assertEquals(created.deposit(), stored.deposit());
        assertEquals(0, stored.lateFee());
        verify(policy, times(1)).isAllowed(equipment, 1, 14);
        verifyNoMoreInteractions(policy);
    }

    private int rentalCount() throws Exception {
        try (var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT COUNT(*) FROM rentals")) {
            result.next();
            return result.getInt(1);
        }
    }

    private void clearDatabase() throws Exception {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM rentals");
            statement.executeUpdate("DELETE FROM equipment");
        }
    }
}
