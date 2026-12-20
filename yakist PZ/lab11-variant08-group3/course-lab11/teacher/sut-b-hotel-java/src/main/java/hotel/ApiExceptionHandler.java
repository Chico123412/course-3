package hotel;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.sql.SQLException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    public record ApiError(String code, String message) {}

    private ResponseEntity<ApiError> error(int status, String code, String message,
                                           Exception ex, HttpServletRequest request) {
        if (status >= 500) {
            log.error("HTTP {} {} → {} [{}]", request.getMethod(), request.getRequestURI(), status, code, ex);
        } else {
            log.warn("HTTP {} {} → {} [{}]", request.getMethod(), request.getRequestURI(), status, code, ex);
        }
        return ResponseEntity.status(status).body(new ApiError(code, message));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> missing(ResourceNotFoundException ex, HttpServletRequest request) {
        return error(404, "NOT_FOUND", ex.getMessage(), ex, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> route(NoResourceFoundException ex, HttpServletRequest request) {
        return error(404, "NOT_FOUND", "Маршрут не знайдено", ex, request);
    }

    @ExceptionHandler(BookingRejectedException.class)
    public ResponseEntity<ApiError> conflict(BookingRejectedException ex, HttpServletRequest request) {
        return error(409, "BOOKING_CONFLICT", ex.getMessage(), ex, request);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> invalid(Exception ex, HttpServletRequest request) {
        return error(400, "INVALID_REQUEST", "Некоректний запит", ex, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("HTTP {} {} → 405 [METHOD_NOT_ALLOWED]", request.getMethod(), request.getRequestURI(), ex);
        return ResponseEntity.status(405).allow(ex.getSupportedHttpMethods().toArray(org.springframework.http.HttpMethod[]::new))
                .body(new ApiError("METHOD_NOT_ALLOWED", "Метод не підтримується"));
    }

    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<ApiError> dataAccess(org.springframework.dao.DataAccessException ex, HttpServletRequest request) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof SQLException sql) return databaseError(sql, ex, request);
            cause = cause.getCause();
        }
        return error(500, "DATABASE_ERROR", "Помилка роботи з БД", ex, request);
    }

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<ApiError> database(SQLException ex, HttpServletRequest request) {
        return databaseError(ex, ex, request);
    }

    private ResponseEntity<ApiError> databaseError(SQLException sql, Exception ex, HttpServletRequest request) {
        String state = sql.getSQLState();
        if ("23505".equals(state)) return error(409, "DUPLICATE_RESOURCE", "Ресурс із таким кодом уже існує", ex, request);
        if ("23503".equals(state)) return error(409, "RESOURCE_CONFLICT", "Конфлікт пов’язаних даних", ex, request);
        if ("23514".equals(state) || "23502".equals(state)) return error(400, "INVALID_REQUEST", "Некоректні дані ресурсу", ex, request);
        return error(500, "DATABASE_ERROR", "Помилка роботи з БД", ex, request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> policy(IllegalStateException ex, HttpServletRequest request) {
        return error(502, "POLICY_UNAVAILABLE", "Зовнішня перевірка недоступна", ex, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> internal(Exception ex, HttpServletRequest request) {
        return error(
                500,
                "INTERNAL_ERROR",
                "Внутрішня помилка сервера", ex, request
        );
    }
}
