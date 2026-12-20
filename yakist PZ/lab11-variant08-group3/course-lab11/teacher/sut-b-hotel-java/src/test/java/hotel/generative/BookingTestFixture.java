package hotel.generative;

import hotel.*;
import java.sql.SQLException;
import java.util.Optional;
import static org.mockito.Mockito.*;

// Нові doubles для кожного випадку, включно з повторними спробами shrinking.
// Захоплена команда репозиторію не є доказом запису до реальної БД.
final class BookingTestFixture {
    final BookingRepository bookings = mock(BookingRepository.class);
    final BookingService service;

    BookingTestFixture(long price) throws SQLException {
        RoomRepository rooms = mock(RoomRepository.class);
        when(rooms.findById(1L)).thenReturn(Optional.of(new Room(1, "101", 2, price)));
        when(bookings.create(any(Booking.class))).thenReturn(1L);
        service = new BookingService(rooms, bookings, (room, nights, guests) -> true);
    }
}
