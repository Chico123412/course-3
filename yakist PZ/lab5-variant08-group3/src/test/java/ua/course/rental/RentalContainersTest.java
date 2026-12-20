package ua.course.rental;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.sql.*;
import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class RentalContainersTest {
    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Container
    static final GenericContainer<?> wiremock =
            new GenericContainer<>("wiremock/wiremock:3.13.1")
                    .withExposedPorts(8080)
                    .waitingFor(Wait.forHttp("/__admin/mappings").forStatusCode(200));

    private WireMock wireMock;
    private Connection connection;
    private EquipmentRepository equipmentRepository;
    private RentalService service;
    private Equipment equipment;

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
    }

    private static URI wireMockBaseUrl() {
        return URI.create("http://" + wiremock.getHost() + ":" + wiremock.getMappedPort(8080) + "/");
    }

    @BeforeAll
    static void applyMigrations() {
        Flyway.configure()
                .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration")
                .executeInTransaction(false)
                .load()
                .migrate();
    }

    @BeforeEach
    void prepareIsolatedState() throws Exception {
        wireMock = new WireMock(wiremock.getHost(), wiremock.getMappedPort(8080));
        WireMock.configureFor(wiremock.getHost(), wiremock.getMappedPort(8080));
        wireMock.resetMappings();
        wireMock.resetRequests();

        connection = connect();
        try (var statement = connection.createStatement()) {
            statement.execute("TRUNCATE rentals, equipment RESTART IDENTITY CASCADE");
        }

        equipmentRepository = new EquipmentRepository(connection);
        equipment = equipmentRepository.create(new Equipment(0, "CAMERA-TC", 10_000, 5));
        service = new RentalService(equipmentRepository, new RentalRepository(connection),
                new HttpRentalPolicy(wireMockBaseUrl(), Duration.ofSeconds(2)));
    }

    @AfterEach
    void closeConnection() throws Exception {
        if (connection != null) connection.close();
    }

    @Test
    @DisplayName("HTTP-дозвіл: оренда і 30% застава збережені в PostgreSQL")
    void allowedRental_persistsCalculatedDeposit() throws Exception {
        wireMock.stubFor(post(urlEqualTo("/rental-policy"))
                .willReturn(okJson("{\"allowed\":true}")));

        RentalOrder created = service.rent(
                new RentalRequest("RENT-TC-OK", equipment.id(), 2, 14, false));

        try (var verificationConnection = connect()) {
            RentalRow stored = readRental(verificationConnection, created.id());
            assertEquals("RENT-TC-OK", stored.reference());
            assertEquals(280_000, stored.total());
            assertEquals(84_000, stored.deposit());
            assertEquals("Active", stored.status());
        }
        verifyPolicyRequests(1, 2, 14);
    }

    @Test
    @DisplayName("Зовнішня бізнес-відмова: HTTP-запит є, запису оренди немає")
    void externalDenial_doesNotPersistRental() throws Exception {
        wireMock.stubFor(post(urlEqualTo("/rental-policy"))
                .willReturn(okJson("{\"allowed\":false}")));

        assertThrows(RentalRejectedException.class, () -> service.rent(
                new RentalRequest("RENT-TC-DENIED", equipment.id(), 2, 5, false)));

        assertDatabaseHasNoRentals();
        verifyPolicyRequests(1, 2, 5);
    }

    @Test
    @DisplayName("HTTP 503: технічна помилка не створює оренду")
    void unavailablePolicy_doesNotPersistRental() throws Exception {
        wireMock.stubFor(post(urlEqualTo("/rental-policy"))
                .willReturn(aResponse().withStatus(503)));

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> service.rent(
                new RentalRequest("RENT-TC-503", equipment.id(), 1, 3, false)));

        assertTrue(error.getMessage().contains("503"));
        assertDatabaseHasNoRentals();
        verifyPolicyRequests(1, 1, 3);
    }

    @Test
    @DisplayName("Локальна відмова: недостатній залишок без HTTP-запиту")
    void insufficientStock_rejectsBeforeHttpCall() throws Exception {
        assertThrows(RentalRejectedException.class, () -> service.rent(
                new RentalRequest("RENT-TC-STOCK", equipment.id(), 6, 3, false)));

        assertDatabaseHasNoRentals();
        verifyPolicyRequests(0, 6, 3);
    }

    private void verifyPolicyRequests(int count, int quantity, int days) {
        wireMock.verify(count, postRequestedFor(urlEqualTo("/rental-policy")));
        if (count > 0) {
            wireMock.verify(count, postRequestedFor(urlEqualTo("/rental-policy"))
                    .withHeader("Content-Type", containing("application/json"))
                    .withRequestBody(matchingJsonPath("$.equipmentId",
                            equalTo(Long.toString(equipment.id()))))
                    .withRequestBody(matchingJsonPath("$.quantity",
                            equalTo(Integer.toString(quantity))))
                    .withRequestBody(matchingJsonPath("$.days",
                            equalTo(Integer.toString(days)))));
        }
    }

    private RentalRow readRental(Connection verificationConnection, long id) throws SQLException {
        try (var query = verificationConnection.prepareStatement(
                "SELECT reference,total,deposit,status FROM rentals WHERE id=?")) {
            query.setLong(1, id);
            try (var result = query.executeQuery()) {
                assertTrue(result.next());
                return new RentalRow(result.getString("reference"), result.getLong("total"),
                        result.getLong("deposit"), result.getString("status"));
            }
        }
    }

    private void assertDatabaseHasNoRentals() throws Exception {
        try (var verificationConnection = connect();
             var statement = verificationConnection.createStatement();
             var result = statement.executeQuery("SELECT COUNT(*) FROM rentals")) {
            assertTrue(result.next());
            assertEquals(0, result.getLong(1));
        }
    }

    private record RentalRow(String reference, long total, long deposit, String status) {}
}

