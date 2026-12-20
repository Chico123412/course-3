package ua.course.rental;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RentalApiTest {

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = System.getenv().getOrDefault("API_BASE_URL", "http://127.0.0.1:8080");
    }

    @Test
    @DisplayName("POST /equipment   : 201, Location та створена модель")
    void createEquipment_returns201LocationAndBody() {
        String code = unique("EQ-CREATE");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of("code", code, "dailyRate", 10_000, "stock", 5))
        .when()
                .post("/equipment")
        .then()
                .statusCode(201)
                .header("Location", matchesPattern("/equipment/\\d+"))
                .body("id", greaterThan(0))
                .body("code", equalTo(code))
                .body("dailyRate", equalTo(10_000))
                .body("stock", equalTo(5));
    }

    @Test
    @DisplayName("GET /equipment/{id}: читання за динамічним id")
    void getEquipmentById_returns200() {
        String code = unique("EQ-GET");
        long equipmentId = createEquipment(code, 12_000, 8);

        given()
                .pathParam("id", equipmentId)
        .when()
                .get("/equipment/{id}")
        .then()
                .statusCode(200)
                .body("id", equalTo((int) equipmentId))
                .body("code", equalTo(code))
                .body("dailyRate", equalTo(12_000))
                .body("stock", equalTo(8));
    }

    @Test
    @DisplayName("GET невідомого ресурсу: 404 та структурована помилка")
    void getMissingEquipment_returns404ErrorBody() {
        given()
        .when()
                .get("/equipment/9223372036854775807")
        .then()
                .statusCode(404)
                .body("code", equalTo("NOT_FOUND"))
                .body("message", not(blankOrNullString()));
    }

    @Test
    @DisplayName("POST /rentals: 201, Location, total, deposit та item")
    void createRental_returns201AndCalculatedBody() {
        long equipmentId = createEquipment(unique("EQ-RENT"), 10_000, 10);
        String reference = unique("RENT-CREATE");

        given()
                .contentType(ContentType.JSON)
                .body(rentalRequest(reference, equipmentId, 2, 7, false))
        .when()
                .post("/rentals")
        .then()
                .statusCode(201)
                .header("Location", matchesPattern("/rentals/\\d+"))
                .body("id", greaterThan(0))
                .body("reference", equalTo(reference))
                .body("total", equalTo(140_000))
                .body("deposit", equalTo(21_000))
                .body("status", equalTo("Active"))
                .body("item.equipmentId", equalTo((int) equipmentId))
                .body("item.quantity", equalTo(2));
    }

    @Test
    @DisplayName("GET /rentals/{id}: збережена оренда читається за id")
    void getRentalById_returns200() {
        long equipmentId = createEquipment(unique("EQ-RENT-GET"), 8_000, 4);
        String reference = unique("RENT-GET");
        long rentalId = createRental(reference, equipmentId, 1, 5, false);

        given()
                .pathParam("id", rentalId)
        .when()
                .get("/rentals/{id}")
        .then()
                .statusCode(200)
                .body("id", equalTo((int) rentalId))
                .body("reference", equalTo(reference))
                .body("total", equalTo(40_000))
                .body("status", equalTo("Active"));
    }

    @Test
    @DisplayName("Workflow POST → GET → return → GET використовує динамічний id")
    void rentalWorkflow_postGetReturnGet_usesDynamicId() {
        long equipmentId = createEquipment(unique("EQ-WORKFLOW"), 15_000, 6);
        long rentalId = createRental(unique("RENT-WORKFLOW"), equipmentId, 2, 3, true);

        given().pathParam("id", rentalId)
        .when().get("/rentals/{id}")
        .then().statusCode(200).body("status", equalTo("Active"));

        given().pathParam("id", rentalId)
        .when().post("/rentals/{id}/return")
        .then().statusCode(200).body("status", equalTo("Returned"));

        given().pathParam("id", rentalId)
        .when().get("/rentals/{id}")
        .then().statusCode(200).body("status", equalTo("Returned"));
    }

    @Test
    @DisplayName("Повторне повернення: 409, а стан після відмови не змінюється")
    void repeatedReturn_returns409AndKeepsStateUnchanged() {
        long equipmentId = createEquipment(unique("EQ-CONFLICT"), 9_000, 5);
        long rentalId = createRental(unique("RENT-CONFLICT"), equipmentId, 1, 4, false);

        given().pathParam("id", rentalId)
        .when().post("/rentals/{id}/return")
        .then().statusCode(200).body("status", equalTo("Returned"));

        Map<String, Object> stateBeforeConflict = getRental(rentalId);

        given().pathParam("id", rentalId)
        .when().post("/rentals/{id}/return")
        .then()
                .statusCode(409)
                .body("code", equalTo("RENTAL_CONFLICT"))
                .body("message", not(blankOrNullString()));

        Map<String, Object> stateAfterConflict = getRental(rentalId);
        assertEquals(stateBeforeConflict, stateAfterConflict,
                "Відхилена повторна дія не повинна змінювати ресурс");
    }

    @Test
    @DisplayName("Некоректна кількість: 400 та код INVALID_REQUEST")
    void createRentalWithInvalidQuantity_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body(rentalRequest(unique("RENT-INVALID"), 1, 0, 5, false))
        .when()
                .post("/rentals")
        .then()
                .statusCode(400)
                .body("code", equalTo("INVALID_REQUEST"))
                .body("message", not(blankOrNullString()));
    }

    @ParameterizedTest(name = "days={0}: total={1}, deposit={2}")
    @CsvSource({
            "13, 260000, 39000",
            "14, 280000, 84000"
    })
    @DisplayName("Особисте правило: ставка депозиту змінюється на межі 14 днів")
    void depositRule_usesFifteenOrThirtyPercent(int days, int expectedTotal, int expectedDeposit) {
        long equipmentId = createEquipment(unique("EQ-DEPOSIT"), 10_000, 5);

        given()
                .contentType(ContentType.JSON)
                .body(rentalRequest(unique("RENT-DEPOSIT"), equipmentId, 2, days, false))
        .when()
                .post("/rentals")
        .then()
                .statusCode(201)
                .body("total", equalTo(expectedTotal))
                .body("deposit", equalTo(expectedDeposit))
                .body("status", equalTo("Active"));
    }

    private static long createEquipment(String code, long dailyRate, int stock) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("code", code, "dailyRate", dailyRate, "stock", stock))
        .when()
                .post("/equipment")
        .then()
                .statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    private static long createRental(String reference, long equipmentId, int quantity, int days, boolean premium) {
        return given()
                .contentType(ContentType.JSON)
                .body(rentalRequest(reference, equipmentId, quantity, days, premium))
        .when()
                .post("/rentals")
        .then()
                .statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getRental(long rentalId) {
        Response response = given().pathParam("id", rentalId)
                .when().get("/rentals/{id}")
                .then().statusCode(200)
                .extract().response();
        return response.as(Map.class);
    }

    private static Map<String, Object> rentalRequest(
            String reference, long equipmentId, int quantity, int days, boolean premium) {
        return Map.of(
                "reference", reference,
                "equipmentId", equipmentId,
                "quantity", quantity,
                "days", days,
                "premium", premium);
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
