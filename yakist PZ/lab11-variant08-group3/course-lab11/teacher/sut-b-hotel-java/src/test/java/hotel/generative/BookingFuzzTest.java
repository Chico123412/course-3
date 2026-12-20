package hotel.generative;

import hotel.*;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingFuzzTest {
    // JAZZER_FUZZ=1 вмикає пошук нових входів; без нього відтворюється корпус.
    // Jazzer змінює рядок та числа, включно з null і крайніми значеннями типів.
    @FuzzTest(maxDuration = "20s")
    void bookingHandlesUnexpectedInput(String reference, long roomId, int nights, int guests)
            throws SQLException {
        var fixture = new BookingTestFixture(100_000);
        Booking result;
        try {
            result = fixture.service.createBooking(new BookingRequest(reference, roomId, nights, guests));
        } catch (ResourceNotFoundException ex) {
            assertNotEquals(1L, roomId);
            verifyNoInteractions(fixture.bookings);
            return;
        } catch (IllegalArgumentException ex) {
            // Не ковтаємо довільний Exception: допустима лише передбачена відмова.
            assertTrue(reference == null || reference.isBlank() || reference.length() > 40
                    || roomId <= 0 || nights < 1 || nights > 30 || guests < 1 || guests > 4);
            verifyNoInteractions(fixture.bookings);
            return;
        } catch (BookingRejectedException ex) {
            assertTrue(guests > 2);
            verifyNoInteractions(fixture.bookings);
            return;
        }
        // Перевіряємо результат успішного входу та команду запису, а не реальну БД.
        assertNotNull(reference);
        assertFalse(reference.isBlank());
        assertTrue(reference.length() <= 40);
        assertEquals(1L, roomId);
        assertTrue(nights >= 1 && nights <= 30);
        assertTrue(guests >= 1 && guests <= 2);
        assertEquals(BookingStatus.CONFIRMED, result.status());
        assertTrue(result.total() >= 0 && result.total() <= 3_000_000);
        verify(fixture.bookings).create(new Booking(0, reference, roomId, nights, guests,
                result.total(), BookingStatus.CONFIRMED));
    }
}
