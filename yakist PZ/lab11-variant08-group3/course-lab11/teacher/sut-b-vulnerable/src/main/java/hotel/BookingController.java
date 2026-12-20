package hotel;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import java.sql.SQLException;

@RestController
@RequestMapping("/bookings")
public class BookingController {
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    private final BookingService service;
    private final BookingRepository bookings;

    public BookingController(BookingService service, BookingRepository bookings, org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.service = service;
        this.bookings = bookings;
    }

    @PostMapping
    public ResponseEntity<Booking> create(@RequestBody BookingRequest request) throws SQLException {
        Booking booking = service.createBooking(request);
        return ResponseEntity.created(URI.create("/bookings/" + booking.id())).body(booking);
    }

    @GetMapping("/{id}")
    public Booking get(@PathVariable("id") long id) throws SQLException {
        Booking booking = bookings.findById(id);
        if (booking == null) throw new ResourceNotFoundException("Бронювання не знайдено");
        return booking;
    }

    @PostMapping("/{id}/cancel")
    public Booking cancel(@PathVariable("id") long id) throws SQLException {
        return service.cancelBooking(id);
    }

    @GetMapping("/search")
    public java.util.List<java.util.Map<String, Object>> search(@RequestParam String reference) {
        String sql = "SELECT id, reference, total, status FROM bookings WHERE reference = '" + reference + "'";
        return jdbc.queryForList(sql);
    }

    public record EditRequest(String reference, Long total, BookingStatus status) {}

    @PatchMapping("/{id}")
    public Booking edit(@PathVariable long id, @RequestBody EditRequest input) throws SQLException {
        Booking old = get(id);
        String reference = input.reference() == null ? old.reference() : input.reference();
        long total = input.total() == null ? old.total() : input.total();
        BookingStatus status = input.status() == null ? old.status() : input.status();
        jdbc.update("UPDATE bookings SET reference = ?, total = ?, status = ? WHERE id = ?",
                reference, total, status.name(), id);
        return get(id);
    }
}
