package ua.course.rental.e2e;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class RentalPage {
    private final Page page;
    private final String baseUrl;

    RentalPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;
        page.navigate(baseUrl + "/index.html");
        assertThat(page.getByTestId("rental-form")).isVisible();
    }

    long createEquipment(String code, long dailyRate, int stock) {
        Locator form = page.locator("#equipment-form");
        form.getByLabel("Код обладнання").fill(code);
        form.getByLabel("Добова ціна, грн").fill(java.math.BigDecimal.valueOf(dailyRate, 2).toPlainString());
        form.getByLabel("Залишок").fill(Integer.toString(stock));
        Response response = clickExpecting(form, "Створити обладнання", "/equipment", 201);
        assertThat(page.getByTestId("equipment-result")).isVisible();
        assertThat(page.locator("#equipment-title")).hasText(code);
        assertThat(page.locator("#equipment-info")).containsText("Залишок: " + stock);
        long id = Long.parseLong(response.headers().get("location").replace("/equipment/", ""));
        assertThat(page.getByTestId("rental-form").getByLabel("Ідентифікатор обладнання"))
                .hasValue(Long.toString(id));
        return id;
    }

    void createRental(String reference, long equipmentId, int quantity, int days, int status) {
        Locator form = page.getByTestId("rental-form");
        form.getByLabel("Код оренди").fill(reference);
        form.getByLabel("Ідентифікатор обладнання").fill(Long.toString(equipmentId));
        form.getByLabel("Кількість", new Locator.GetByLabelOptions().setExact(true)).fill(Integer.toString(quantity));
        form.getByLabel("Кількість днів").fill(Integer.toString(days));
        clickExpecting(form, "Оформити оренду", "/rentals", status);
    }

    void findRental(long rentalId) {
        Locator form = page.locator("#lookup-form");
        form.getByLabel("Ідентифікатор оренди").fill(Long.toString(rentalId));
        Response response = page.waitForResponse(r -> matches(r, "/rentals/" + rentalId, "GET"),
                () -> form.getByRole(AriaRole.BUTTON).click());
        assertEquals(200, response.status());
        assertThat(page.getByTestId("rental-id")).hasText(Long.toString(rentalId));
    }

    void returnRental(long rentalId) {
        clickExpecting(page.locator("#return-form"), "Повернути обладнання", "/rentals/" + rentalId + "/return", 200);
    }

    void reloadRental(long rentalId) {
        Response response = page.waitForResponse(r -> matches(r, "/rentals/" + rentalId, "GET"),
                () -> page.reload());
        assertEquals(200, response.status());
        assertThat(page.getByTestId("rental-id")).hasText(Long.toString(rentalId));
    }

    void expectRental(String reference, String status, long total, long deposit) {
        assertThat(page.getByTestId("rental-result")).isVisible();
        assertThat(page.locator("#rental-reference")).hasText(reference);
        assertThat(page.getByTestId("rental-status")).hasText(status);
        assertThat(page.getByTestId("rental-total")).hasAttribute("data-kopecks", Long.toString(total));
        assertThat(page.getByTestId("rental-deposit")).hasAttribute("data-kopecks", Long.toString(deposit));
    }

    void expectError(String text) {
        assertThat(page.getByRole(AriaRole.ALERT)).isVisible();
        assertThat(page.getByRole(AriaRole.ALERT)).hasText(text);
    }

    private Response clickExpecting(Locator form, String button, String path, int status) {
        Response response = page.waitForResponse(r -> matches(r, path, "POST"),
                () -> form.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(button)).click());
        assertEquals(status, response.status());
        return response;
    }

    private boolean matches(Response response, String path, String method) {
        return response.url().equals(baseUrl + path) && response.request().method().equals(method);
    }
}
