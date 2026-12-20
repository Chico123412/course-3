package hotel.generative;

import hotel.*;
import net.jqwik.api.*;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingPropertiesTest {
    record BookingCase(BookingRequest request, long price) {}

    @Provide
    Arbitrary<BookingCase> validBookings() {
        // Власний генератор доменних даних: валідна заявка та ціна в копійках.
        // Явно додаємо краї діапазону та обидві сторони порогу знижки.
        Arbitrary<Integer> nights = Arbitraries.oneOf(
                Arbitraries.of(1, 6, 7, 30), Arbitraries.integers().between(1, 30));
        return Combinators.combine(nights, Arbitraries.integers().between(1, 2),
                Arbitraries.longs().between(1, 1_000_000))
                .as((n, guests, price) -> new BookingCase(
                        new BookingRequest("LECTURE", 1, n, guests), price));
    }

    // tries — бюджет генерації. jqwik друкує seed, а при помилці мінімізує приклад.
    // Для відтворення можна тимчасово додати seed = "значення зі звіту" до @Property.
    @Property(tries = 300)
    void totalStaysWithinBasePrice(@ForAll("validBookings") BookingCase data) throws SQLException {
        var fixture = new BookingTestFixture(data.price());
        Booking result = fixture.service.createBooking(data.request());
        assertTrue(result.total() >= 0);
        assertTrue(result.total() <= data.price() * data.request().nights());
        assertEquals(BookingStatus.CONFIRMED, result.status());
    }

    @Property(tries = 300)
    void personalDiscountRule(@ForAll("validBookings") BookingCase data) throws SQLException {
        var fixture = new BookingTestFixture(data.price());
        Booking result = fixture.service.createBooking(data.request());
        long base = data.price() * data.request().nights();
        // До 7 ночей знижки немає. Далі знижка 5%, округлена вниз до копійки.
        // Незалежний розрахунок через BigDecimal робить правило округлення явним.
        long discount = data.request().nights() < 7 ? 0 :
                java.math.BigDecimal.valueOf(base).multiply(new java.math.BigDecimal("0.05"))
                        .setScale(0, java.math.RoundingMode.DOWN).longValueExact();
        assertEquals(base - discount, result.total());
    }

    @Property(tries = 300)
    void cancellationPreservesPrice(@ForAll("validBookings") BookingCase data) throws SQLException {
        var fixture = new BookingTestFixture(data.price());
        Booking original = fixture.service.createBooking(data.request());
        when(fixture.bookings.findById(original.id())).thenReturn(original);
        Booking cancelled = fixture.service.cancelBooking(original.id());
        // Скасування змінює статус, але не початкову суму бронювання.
        assertEquals(BookingStatus.CANCELLED, cancelled.status());
        assertEquals(original.total(), cancelled.total());
        assertEquals(original.id(), cancelled.id());
        verify(fixture.bookings).updateStatus(original.id(), BookingStatus.CANCELLED);
    }
}
