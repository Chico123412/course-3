package hotel.generative;

import hotel.BookingRequest;
import org.junit.jupiter.api.Test;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingBoundaryTest {
    @Test
    void discountStartsAtSevenNights() throws SQLException {
        // Детермінований приклад межі з області генератора, не вигаданий знайдений дефект.
        // Кожен сценарій отримує окремі doubles, тому порядок запусків не впливає.
        var sixNights = new BookingTestFixture(100_000);
        assertEquals(600_000, sixNights.service.createBooking(
                new BookingRequest("SIX", 1, 6, 2)).total());

        var sevenNights = new BookingTestFixture(100_000);
        assertEquals(665_000, sevenNights.service.createBooking(
                new BookingRequest("SEVEN", 1, 7, 2)).total());
    }
}
