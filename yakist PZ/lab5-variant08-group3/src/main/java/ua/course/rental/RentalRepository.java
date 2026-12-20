package ua.course.rental;

import java.sql.*;
import java.util.*;

public class RentalRepository {
    private final Connection connection;
    private static final String SELECT = "SELECT r.id,r.reference,r.days,r.premium,r.total,r.late_fee," +
            "r.deposit,r.status,i.id AS item_id,i.equipment_id,i.quantity,i.daily_rate " +
            "FROM rentals r JOIN rental_items i ON i.rental_id=r.id ";

    public RentalRepository(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    public RentalOrder create(RentalOrder rental) throws SQLException {
        if (!connection.getAutoCommit()) throw new IllegalStateException("Потрібне з'єднання з autoCommit=true");
        connection.setAutoCommit(false);
        Throwable failure = null;
        boolean rollbackFailed = false;
        try {
            long id;
            try (var query = connection.prepareStatement(
                    "INSERT INTO rentals(reference,days,premium,total,late_fee,deposit,status) " +
                            "VALUES (?,?,?,?,?,?,?) RETURNING id")) {
                query.setString(1, rental.reference());
                query.setInt(2, rental.days());
                query.setBoolean(3, rental.premium());
                query.setLong(4, rental.total());
                query.setLong(5, rental.lateFee());
                query.setLong(6, rental.deposit());
                query.setString(7, rental.status().name());
                try (var result = query.executeQuery()) {
                    result.next();
                    id = result.getLong(1);
                }
            }
            var item = rental.item();
            long itemId;
            try (var query = connection.prepareStatement(
                    "INSERT INTO rental_items(rental_id,equipment_id,quantity,daily_rate) " +
                            "VALUES (?,?,?,?) RETURNING id")) {
                query.setLong(1, id);
                query.setLong(2, item.equipmentId());
                query.setInt(3, item.quantity());
                query.setLong(4, item.dailyRate());
                try (var result = query.executeQuery()) {
                    result.next();
                    itemId = result.getLong(1);
                }
            }
            var saved = new RentalOrder(id, rental.reference(), rental.days(), rental.premium(),
                    rental.total(), rental.lateFee(), rental.deposit(), rental.status(),
                    new RentalItem(itemId, item.equipmentId(), item.quantity(), item.dailyRate()));
            connection.commit();
            return saved;
        } catch (SQLException | RuntimeException | Error error) {
            failure = error;
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackFailed = true;
                error.addSuppressed(rollbackError);
                try {
                    connection.close();
                } catch (SQLException closeError) {
                    error.addSuppressed(closeError);
                }
            }
            throw error;
        } finally {
            if (!rollbackFailed) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException restoreError) {
                    if (failure != null) failure.addSuppressed(restoreError);
                    else throw restoreError;
                }
            }
        }
    }

    public RentalOrder findById(long id) throws SQLException {
        try (var query = connection.prepareStatement(SELECT + "WHERE r.id=?")) {
            query.setLong(1, id);
            try (var result = query.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public List<RentalOrder> findRentals(long equipmentId, RentalStatus status) throws SQLException {
        if (equipmentId <= 0 || status == null) throw new IllegalArgumentException("Некоректний фільтр");
        try (var query = connection.prepareStatement(
                SELECT + "WHERE i.equipment_id=? AND r.status=? ORDER BY r.id")) {
            query.setLong(1, equipmentId);
            query.setString(2, status.name());
            var result = new ArrayList<RentalOrder>();
            try (var rows = query.executeQuery()) {
                while (rows.next()) result.add(map(rows));
            }
            return result;
        }
    }

    public void markReturned(long id, long lateFee) throws SQLException {
        if (lateFee < 0) throw new IllegalArgumentException("Доплата не може бути від'ємною");
        try (var query = connection.prepareStatement(
                "UPDATE rentals SET status='Returned',late_fee=? WHERE id=? AND status='Active'")) {
            query.setLong(1, lateFee);
            query.setLong(2, id);
            if (query.executeUpdate() == 0) throw new RentalRejectedException("Активну оренду не знайдено");
        }
    }

    public void delete(long id) throws SQLException {
        try (var query = connection.prepareStatement("DELETE FROM rentals WHERE id=?")) {
            query.setLong(1, id);
            query.executeUpdate();
        }
    }

    private RentalOrder map(ResultSet result) throws SQLException {
        return new RentalOrder(result.getLong("id"), result.getString("reference"), result.getInt("days"),
                result.getBoolean("premium"), result.getLong("total"), result.getLong("late_fee"),
                result.getLong("deposit"), RentalStatus.valueOf(result.getString("status")),
                new RentalItem(result.getLong("item_id"), result.getLong("equipment_id"),
                        result.getInt("quantity"), result.getLong("daily_rate")));
    }
}

