package hotel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class HotelUITest {

    private WebDriver driver;
    private WebDriverWait wait;

    /**
     * Виконується перед кожним тестом.
     *
     * Створюємо браузер,
     * налаштовуємо explicit wait
     * і відкриваємо SUT C.
     */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();

        wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(5)
        );

        driver.get(
                "http://127.0.0.1:8080/index.html"
        );
    }

    /**
     * Виконується після кожного тесту.
     *
     * Закриваємо браузер незалежно
     * від того, пройшов тест чи впав.
     */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Генеруємо унікальний номер кімнати.
     *
     * Поле має обмеження до 10 символів,
     * тому використовуємо R + останні 7 цифр timestamp.
     */
    private String uniqueRoomNumber() {
        String timestamp =
                String.valueOf(System.currentTimeMillis());

        return "R" + timestamp.substring(
                timestamp.length() - 7
        );
    }

    /**
     * Генеруємо унікальний код бронювання.
     *
     * Дані залишаються в БД після тестів,
     * тому кожен сценарій використовує
     * власне значення.
     */
    private String uniqueBookingReference(
            String prefix
    ) {
        return prefix
                + "-"
                + System.currentTimeMillis();
    }

    /**
     * Створення номера через UI.
     *
     * capacity — місткість номера;
     * price — ціна за ніч у гривнях.
     *
     * Після успішного створення frontend
     * автоматично підставляє roomId
     * у форму бронювання.
     */
    private void createRoom(
            int capacity,
            int price
    ) {
        String roomNumber =
                uniqueRoomNumber();

        // Номер кімнати
        WebElement numberInput =
                driver.findElement(
                        By.name("number")
                );

        numberInput.clear();
        numberInput.sendKeys(roomNumber);

        // Місткість
        WebElement capacityInput =
                driver.findElement(
                        By.name("capacity")
                );

        capacityInput.clear();
        capacityInput.sendKeys(
                String.valueOf(capacity)
        );

        // Ціна за ніч
        WebElement priceInput =
                driver.findElement(
                        By.name("price")
                );

        priceInput.clear();
        priceInput.sendKeys(
                String.valueOf(price)
        );

        // Натискаємо "Створити номер"
        driver.findElement(
                By.xpath(
                        "//button[normalize-space()='Створити номер']"
                )
        ).click();

        /**
         * Чекаємо не фіксовану кількість секунд,
         * а появу конкретного UI-результату.
         */
        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                By.cssSelector(
                                        "[data-testid='room-result']"
                                )
                        )
        );

        // Перевіряємо, що показано саме наш номер
        WebElement roomTitle =
                driver.findElement(
                        By.id("room-title")
                );

        assertTrue(
                roomTitle
                        .getText()
                        .contains(roomNumber)
        );
    }

    /**
     * Створення бронювання через UI.
     */
    private void createBooking(
            int nights,
            int guests,
            String prefix
    ) {
        String reference =
                uniqueBookingReference(prefix);

        // Код бронювання
        WebElement referenceInput =
                driver.findElement(
                        By.name("reference")
                );

        referenceInput.clear();
        referenceInput.sendKeys(reference);

        // Кількість ночей
        WebElement nightsInput =
                driver.findElement(
                        By.name("nights")
                );

        nightsInput.clear();
        nightsInput.sendKeys(
                String.valueOf(nights)
        );

        // Кількість гостей
        WebElement guestsInput =
                driver.findElement(
                        By.name("guests")
                );

        guestsInput.clear();
        guestsInput.sendKeys(
                String.valueOf(guests)
        );

        // Натискаємо "Забронювати"
        driver.findElement(
                By.xpath(
                        "//button[normalize-space()='Забронювати']"
                )
        ).click();
    }

    /**
     * Допоміжний метод:
     * отримати status бронювання.
     */
    private WebElement bookingStatus() {
        return driver.findElement(
                By.id("booking-status")
        );
    }

    /**
     * Допоміжний метод:
     * отримати total бронювання.
     */
    private WebElement bookingTotal() {
        return driver.findElement(
                By.id("booking-total")
        );
    }

    /**
     * Позитивний E2E-сценарій.
     *
     * 1. Створюємо номер.
     * 2. Створюємо бронювання.
     * 3. Перевіряємо, що результат з'явився.
     * 4. Перевіряємо статус CONFIRMED.
     */
    @Test
    void createsRoomAndBookingSuccessfully() {
        createRoom(
                2,
                1000
        );

        createBooking(
                3,
                2,
                "STAY"
        );

        // Чекаємо появи результату бронювання
        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                By.cssSelector(
                                        "[data-testid='booking-result']"
                                )
                        )
        );

        // Чекаємо фактичний статус від API
        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CONFIRMED"
                        )
        );

        // Перевіряємо текст для користувача
        assertEquals(
                "Підтверджено",
                bookingStatus().getText()
        );

        // Перевіряємо технічний статус
        assertEquals(
                "CONFIRMED",
                bookingStatus()
                        .getAttribute("data-status")
        );

        // ID бронювання повинен існувати
        String bookingId =
                driver.findElement(
                        By.id("booking-id")
                ).getText();

        assertFalse(
                bookingId.isBlank()
        );

        // URL після створення містить booking ID
        assertTrue(
                driver
                        .getCurrentUrl()
                        .matches(
                                ".*\\?booking=\\d+#booking"
                        )
        );

        // Перевіряємо повідомлення про успіх
        WebElement notice =
                driver.findElement(
                        By.id("notice")
                );

        assertEquals(
                "Бронювання створено.",
                notice.getText()
        );
    }

    /**
     * Бізнес-дія + persistence.
     *
     * 1. Створюємо бронювання.
     * 2. Скасовуємо.
     * 3. Перевіряємо CANCELLED.
     * 4. Reload.
     * 5. Повторно перевіряємо CANCELLED.
     */
    @Test
    void cancelsBookingAndKeepsStateAfterReload() {
        createRoom(
                2,
                1000
        );

        createBooking(
                3,
                2,
                "CANCEL"
        );

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CONFIRMED"
                        )
        );

        // Виконуємо бізнес-дію через UI
        driver.findElement(
                By.id("cancel-booking")
        ).click();

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CANCELLED"
                        )
        );

        assertEquals(
                "Скасовано",
                bookingStatus().getText()
        );

        /**
         * Перезавантажуємо сторінку.
         *
         * URL містить ?booking=<id>,
         * тому frontend знову зробить GET
         * до backend і завантажить запис із БД.
         */
        driver
                .navigate()
                .refresh();

        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                By.cssSelector(
                                        "[data-testid='booking-result']"
                                )
                        )
        );

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CANCELLED"
                        )
        );

        assertEquals(
                "CANCELLED",
                bookingStatus()
                        .getAttribute("data-status")
        );
    }

    /**
     * Негативний E2E-сценарій:
     * повторне скасування.
     *
     * Перше скасування дозволене.
     * Друге backend повинен відхилити.
     */
    @Test
    void showsBackendErrorOnRepeatedCancellation() {
        createRoom(
                2,
                1000
        );

        createBooking(
                3,
                2,
                "REPEAT"
        );

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CONFIRMED"
                        )
        );

        // Перше скасування
        driver.findElement(
                By.id("cancel-booking")
        ).click();

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CANCELLED"
                        )
        );

        // Друге скасування — backend rejection
        driver.findElement(
                By.id("cancel-booking")
        ).click();

        // Чекаємо появу role=alert / #error
        WebElement error =
                wait.until(
                        ExpectedConditions
                                .visibilityOfElementLocated(
                                        By.id("error")
                                )
                );

        assertFalse(
                error.getText().isBlank()
        );

        // Статус не повинен змінитися
        assertEquals(
                "CANCELLED",
                bookingStatus()
                        .getAttribute("data-status")
        );
    }

    /**
     * Негативний сценарій:
     * кількість гостей більша за місткість номера.
     *
     * HTML дозволяє ввести 3,
     * але backend повинен відхилити booking,
     * якщо capacity = 2.
     */
    @Test
    void rejectsBookingWhenGuestCountExceedsCapacity() {
        createRoom(
                2,
                1000
        );

        String reference =
                uniqueBookingReference(
                        "CAPACITY"
                );

        driver.findElement(
                By.name("reference")
        ).sendKeys(reference);

        WebElement nights =
                driver.findElement(
                        By.name("nights")
                );

        nights.clear();
        nights.sendKeys("2");

        WebElement guests =
                driver.findElement(
                        By.name("guests")
                );

        guests.clear();
        guests.sendKeys("3");

        driver.findElement(
                By.xpath(
                        "//button[normalize-space()='Забронювати']"
                )
        ).click();

        // Backend rejection має з'явитися в UI
        WebElement error =
                wait.until(
                        ExpectedConditions
                                .visibilityOfElementLocated(
                                        By.id("error")
                                )
                );

        assertFalse(
                error.getText().isBlank()
        );

        /**
         * Успішний booking-result не повинен
         * стати видимим.
         */
        WebElement bookingResult =
                driver.findElement(
                        By.id("booking-result")
                );

        assertFalse(
                bookingResult.isDisplayed()
        );
    }

    /**
     * Персональне бізнес-правило:
     * до 7 ночей знижки немає.
     *
     * 1000 грн × 6 = 6000 грн
     * = 600000 копійок.
     */
    @Test
    void doesNotApplyDiscountForSixNights() {
        createRoom(
                2,
                1000
        );

        createBooking(
                6,
                2,
                "DISC-6"
        );

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CONFIRMED"
                        )
        );

        assertEquals(
                "600000",
                bookingTotal()
                        .getAttribute("data-kopecks")
        );
    }

    /**
     * Персональне бізнес-правило:
     * від 7 ночей застосовується знижка 5%.
     *
     * 1000 × 7 = 7000 грн
     * 7000 - 5% = 6650 грн
     * = 665000 копійок.
     */
    @Test
    void appliesDiscountForSevenNights() {
        createRoom(
                2,
                1000
        );

        createBooking(
                7,
                2,
                "DISC-7"
        );

        wait.until(
                ExpectedConditions
                        .attributeToBe(
                                By.id("booking-status"),
                                "data-status",
                                "CONFIRMED"
                        )
        );

        assertEquals(
                "665000",
                bookingTotal()
                        .getAttribute("data-kopecks")
        );
    }

    /**
     * Приклад створення screenshot.
     *
     * Цей метод можна викликати
     * у разі падіння тесту.
     */
    private void takeScreenshot(
            String filename
    ) throws IOException {
        File screenshot =
                ((TakesScreenshot) driver)
                        .getScreenshotAs(
                                OutputType.FILE
                        );

        Files.copy(
                screenshot.toPath(),
                Path.of(filename),
                StandardCopyOption.REPLACE_EXISTING
        );
    }
}