package ua.course.rental.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import ua.course.rental.RentalApplication;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("UI/E2E: прокат обладнання")
class RentalUiE2EIT {
    private final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("rental_e2e").withUsername("rental_student").withPassword("rental_pass");
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newHttpClient();
    private ConfigurableApplicationContext application;
    private Playwright playwright;
    private Browser browser;
    private BrowserContext browserContext;
    private Page page;
    private String baseUrl;
    private String artifactName;

    @RegisterExtension
    final TestWatcher artifactsOnFailure = new TestWatcher() {
        @Override
        public void testFailed(org.junit.jupiter.api.extension.ExtensionContext context, Throwable cause) {
            saveFailureArtifacts();
            closeBrowser();
        }

        @Override
        public void testSuccessful(org.junit.jupiter.api.extension.ExtensionContext context) {
            closeBrowser();
        }
    };

    @BeforeAll
    void startRealSystem() {
        postgres.start();
        Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration").load().migrate();
        application = new SpringApplicationBuilder(RentalApplication.class)
                .run("--server.port=0", "--server.address=127.0.0.1",
                        "--spring.datasource.url=" + postgres.getJdbcUrl(),
                        "--spring.datasource.username=" + postgres.getUsername(),
                        "--spring.datasource.password=" + postgres.getPassword(),
                        "--spring.web.resources.static-locations=classpath:/static/");
        int port = ((WebServerApplicationContext) application).getWebServer().getPort();
        baseUrl = "http://127.0.0.1:" + port;
        playwright = Playwright.create();
    }

    @AfterAll
    void stopRealSystem() {
        closeBrowser();
        if (playwright != null) playwright.close();
        if (application != null) application.close();
        postgres.stop();
    }

    @Test
    @DisplayName("Створення обладнання через UI у Chromium і Firefox")
    void createsEquipmentInTwoBrowsers() {
        for (String browserName : new String[]{"chromium", "firefox"}) {
            openBrowser(browserName, "cross-browser-" + browserName);
            RentalPage rentalPage = new RentalPage(page, baseUrl);
            String code = unique("E2E-CROSS");
            Assertions.assertTrue(rentalPage.createEquipment(code, 10_000, 5) > 0);
            System.out.println("Створення обладнання: " + browserName + " — OK");
            closeBrowser();
        }
    }

    @Test
    @DisplayName("Персональне правило: до 13 днів застава становить 15%")
    void calculatesFifteenPercentDeposit() throws Exception {
        openBrowser("chromium", "deposit-15-percent");
        long equipmentId = createEquipmentByApi(unique("E2E-SHORT"), 10_000, 10);
        RentalPage rentalPage = new RentalPage(page, baseUrl);
        String reference = unique("RENT-SHORT");
        rentalPage.createRental(reference, equipmentId, 2, 13, 201);
        rentalPage.expectRental(reference, "Активна", 260_000, 39_000);
    }

    @Test
    @DisplayName("Персональне правило: від 14 днів застава становить 30%")
    void calculatesThirtyPercentDeposit() throws Exception {
        openBrowser("chromium", "deposit-30-percent");
        long equipmentId = createEquipmentByApi(unique("E2E-LONG"), 10_000, 10);
        RentalPage rentalPage = new RentalPage(page, baseUrl);
        String reference = unique("RENT-LONG");
        rentalPage.createRental(reference, equipmentId, 2, 14, 201);
        rentalPage.expectRental(reference, "Активна", 280_000, 84_000);
    }

    @Test
    @DisplayName("Повернення через UI зберігає статус Returned після reload")
    void returnsRentalAndPersistsStateAfterReload() throws Exception {
        openBrowser("chromium", "return-reload");
        long equipmentId = createEquipmentByApi(unique("E2E-RETURN"), 10_000, 5);
        String reference = unique("RENT-RETURN");
        long rentalId = createRentalByApi(reference, equipmentId, 1, 7);
        RentalPage rentalPage = new RentalPage(page, baseUrl);
        rentalPage.findRental(rentalId);
        rentalPage.expectRental(reference, "Активна", 70_000, 10_500);
        rentalPage.returnRental(rentalId);
        rentalPage.expectRental(reference, "Повернено", 70_000, 10_500);
        rentalPage.reloadRental(rentalId);
        rentalPage.expectRental(reference, "Повернено", 70_000, 10_500);
    }

    @Test
    @DisplayName("Backend відхиляє через UI оренду з недостатнім залишком")
    void showsBackendBusinessRejection() throws Exception {
        openBrowser("chromium", "business-rejection");
        long equipmentId = createEquipmentByApi(unique("E2E-STOCK"), 10_000, 2);
        RentalPage rentalPage = new RentalPage(page, baseUrl);
        rentalPage.createRental(unique("RENT-STOCK"), equipmentId, 3, 5, 409);
        rentalPage.expectError("Недостатньо обладнання");
        assertThat(page.getByTestId("rental-result")).isHidden();
    }

    private void openBrowser(String name, String artifactName) {
        closeBrowser();
        this.artifactName = artifactName;
        browser = switch (name) {
            case "firefox" -> playwright.firefox().launch();
            default -> playwright.chromium().launch();
        };
        browserContext = browser.newContext();
        browserContext.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
        page = browserContext.newPage();
    }

    private void saveFailureArtifacts() {
        if (page == null || browserContext == null) return;
        try {
            Path directory = Path.of("target", "e2e-artifacts");
            Files.createDirectories(directory);
            page.screenshot(new Page.ScreenshotOptions().setPath(directory.resolve(artifactName + ".png")).setFullPage(true));
            browserContext.tracing().stop(new Tracing.StopOptions().setPath(directory.resolve(artifactName + "-trace.zip")));
        } catch (Exception ignored) {
            // Diagnostic collection must not replace the original test failure.
        }
    }

    private void closeBrowser() {
        if (browserContext != null) {
            try { browserContext.tracing().stop(); } catch (Exception ignored) { }
            browserContext.close();
        }
        if (browser != null) browser.close();
        page = null;
        browserContext = null;
        browser = null;
    }

    private long createEquipmentByApi(String code, long dailyRate, int stock) throws Exception {
        return post("/equipment", "{\"code\":\"" + code + "\",\"dailyRate\":" + dailyRate + ",\"stock\":" + stock + "}").get("id").asLong();
    }

    private long createRentalByApi(String reference, long equipmentId, int quantity, int days) throws Exception {
        String body = "{\"reference\":\"" + reference + "\",\"equipmentId\":" + equipmentId
                + ",\"quantity\":" + quantity + ",\"days\":" + days + ",\"premium\":false}";
        return post("/rentals", body).get("id").asLong();
    }

    private JsonNode post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        Assertions.assertEquals(201, response.statusCode(), response.body());
        return json.readTree(response.body());
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
