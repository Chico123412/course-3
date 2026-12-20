import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationService.TerraceAvailability terrace;

    @Mock
    private ReservationService.SeatAvailability seats;

    @Mock
    private ReservationService.ReservationRepository reservations;

    private ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService(terrace, seats, reservations);
    }

    @ParameterizedTest(name = "[{index}] guests={0}, hours={1}, terrace={2}, celebration={3} -> {4} коп.")
    @MethodSource("validDepositCases")
    @DisplayName("Розрахунок депозиту для валідних комбінацій")
    void process_validCombinations_calculatesExpectedDeposit(
            int guests, int hoursBefore, boolean isTerrace, boolean isCelebration, long expectedDeposit) {

        when(seats.freeSeats()).thenReturn(12);
        if (isTerrace) {
            when(terrace.isOpen()).thenReturn(true);
        }
        ReservationService.Request request =
                new ReservationService.Request(guests, hoursBefore, isTerrace, isCelebration);


        ReservationService.Result result = service.process(request);


        assertEquals("Підтверджено", result.status());
        assertEquals(guests, result.guests());
        assertEquals(isTerrace ? "Тераса" : "Зал", result.zone());
        assertEquals(expectedDeposit, result.deposit());
        verify(reservations).save(request, result);
    }

    private static Stream<Arguments> validDepositCases() {
        return Stream.of(
                Arguments.of(5, 25, false, false, 0L),
                Arguments.of(6, 25, false, false, 60_000L),
                Arguments.of(6, 25, true, false, 65_000L),
                Arguments.of(6, 25, false, true, 68_000L),
                Arguments.of(5, 23, false, false, 3_000L),
                Arguments.of(6, 23, true, false, 68_000L)
        );
    }

    @Test
    @DisplayName("Успішна резервація зберігається один раз із правильними аргументами")
    void process_success_savesExactlyOnceWithCorrectArguments() {

        when(seats.freeSeats()).thenReturn(10);
        ReservationService.Request request = new ReservationService.Request(6, 48, false, true);


        ReservationService.Result returnedResult = service.process(request);


        ArgumentCaptor<ReservationService.Request> requestCaptor =
                ArgumentCaptor.forClass(ReservationService.Request.class);
        ArgumentCaptor<ReservationService.Result> resultCaptor =
                ArgumentCaptor.forClass(ReservationService.Result.class);

        verify(reservations, times(1)).save(requestCaptor.capture(), resultCaptor.capture());
        assertEquals(request, requestCaptor.getValue());
        assertEquals(returnedResult, resultCaptor.getValue());
        assertEquals(68_000L, resultCaptor.getValue().deposit());
    }

    @Test
    @DisplayName("Закрита тераса дає відмову без перевірки місць і збереження")
    void process_closedTerrace_rejectsAndStopsFurtherInteractions() {

        when(terrace.isOpen()).thenReturn(false);
        ReservationService.Request request = new ReservationService.Request(4, 48, true, false);


        ReservationService.Result result = service.process(request);

        assertEquals(new ReservationService.Result("Тераса недоступна", 0, "", 0), result);
        verify(terrace, times(1)).isOpen();
        verifyNoInteractions(seats);
        verifyNoInteractions(reservations);
    }

    @Test
    @DisplayName("Брак місць дає відмову і резервація не зберігається")
    void process_insufficientSeats_rejectsAndDoesNotSave() {

        when(seats.freeSeats()).thenReturn(3);
        ReservationService.Request request = new ReservationService.Request(4, 48, false, false);


        ReservationService.Result result = service.process(request);


        assertEquals(new ReservationService.Result("Недостатньо місць", 0, "", 0), result);
        verify(seats, times(1)).freeSeats();
        verifyNoInteractions(terrace);
        verifyNoInteractions(reservations);
    }

    @Test
    @DisplayName("Відсутня заявка спричиняє помилку валідації без виклику залежностей")
    void process_nullRequest_throwsValidationErrorWithoutInteractions() {

        assertThrows(IllegalArgumentException.class, () -> service.process(null));
        verifyNoInteractions(terrace, seats, reservations);
    }

    @ParameterizedTest(name = "[{index}] guests={0}, hours={1}")
    @MethodSource("invalidRangeCases")
    @DisplayName("Значення поза діапазонами відхиляються до бізнес-логіки")
    void process_valuesOutsideRanges_throwValidationErrorWithoutInteractions(int guests, int hoursBefore) {

        ReservationService.Request request =
                new ReservationService.Request(guests, hoursBefore, false, false);

        assertThrows(IllegalArgumentException.class, () -> service.process(request));
        verifyNoInteractions(terrace, seats, reservations);
    }

    private static Stream<Arguments> invalidRangeCases() {
        return Stream.of(
                Arguments.of(0, 48),
                Arguments.of(13, 48),
                Arguments.of(5, 1),
                Arguments.of(5, 721)
        );
    }

    @Test
    @DisplayName("Від’ємна кількість місць спричиняє помилку обслуговування без збереження")
    void process_negativeAvailableSeats_throwsServiceErrorAndDoesNotSave() {

        when(seats.freeSeats()).thenReturn(-1);
        ReservationService.Request request = new ReservationService.Request(4, 48, false, false);

        assertThrows(IllegalStateException.class, () -> service.process(request));
        verify(seats, times(1)).freeSeats();
        verifyNoInteractions(reservations);
    }

    @Test
    @DisplayName("Виняток залежності передається далі, а резервація не зберігається")
    void process_seatAvailabilityThrows_propagatesExceptionAndDoesNotSave() {

        IllegalStateException dependencyFailure = new IllegalStateException("Сервіс місць недоступний");
        when(seats.freeSeats()).thenThrow(dependencyFailure);
        ReservationService.Request request = new ReservationService.Request(4, 48, false, false);

        IllegalStateException actual =
                assertThrows(IllegalStateException.class, () -> service.process(request));

        assertEquals(dependencyFailure, actual);
        verify(seats, times(1)).freeSeats();
        verifyNoInteractions(reservations);
    }

    @Test
    @DisplayName("Фактична реалізація помилково відхиляє 12 гостей")
    void process_twelveGuests_isRejectedByImplementation() {

        ReservationService.Request request = new ReservationService.Request(12, 48, false, false);

        assertThrows(IllegalArgumentException.class, () -> service.process(request));
        verifyNoInteractions(terrace, seats, reservations);
    }

    @Test
    @DisplayName("Фактична доплата за терасу зі святом становить 13 000 замість 15 000")
    void process_terraceWithCelebration_usesActualSurcharge() {

        when(terrace.isOpen()).thenReturn(true);
        when(seats.freeSeats()).thenReturn(12);
        ReservationService.Request request = new ReservationService.Request(6, 48, true, true);

        ReservationService.Result result = service.process(request);

        assertEquals(73_000L, result.deposit());
        verify(reservations).save(request, result);
    }

    @Test
    @DisplayName("Фактична реалізація помилково додає терміновість на 24-й годині")
    void process_exactlyTwentyFourHours_usesActualUrgencyRule() {

        when(seats.freeSeats()).thenReturn(12);
        ReservationService.Request request = new ReservationService.Request(5, 24, false, false);

        ReservationService.Result result = service.process(request);

        assertEquals(3_000L, result.deposit());
        verify(reservations).save(request, result);
    }

    @Test
    @DisplayName("Мінімальні значення та рівно достатня кількість місць дають підтвердження")
    void process_minimumValuesAndExactlyEnoughSeats_confirmsReservation() {

        when(seats.freeSeats()).thenReturn(1);
        ReservationService.Request request =
                new ReservationService.Request(1, 2, false, false);

        ReservationService.Result result = service.process(request);

        assertEquals(
                new ReservationService.Result("Підтверджено", 1, "Зал", 3_000),
                result
        );
        verify(reservations).save(request, result);
    }

    @Test
    @DisplayName("Фактична верхня межа 11 гостей і 720 годин приймається")
    void process_implementedUpperBoundValues_confirmsReservation() {

        when(seats.freeSeats()).thenReturn(11);
        ReservationService.Request request =
                new ReservationService.Request(11, 720, false, false);

        ReservationService.Result result = service.process(request);

        assertEquals(
                new ReservationService.Result("Підтверджено", 11, "Зал", 110_000),
                result
        );
        verify(reservations).save(request, result);
    }

    @Test
    @DisplayName("Нуль вільних місць є бізнес-відмовою, а не помилкою обслуговування")
    void process_zeroAvailableSeats_returnsInsufficientSeats() {

        when(seats.freeSeats()).thenReturn(0);
        ReservationService.Request request =
                new ReservationService.Request(1, 48, false, false);

        ReservationService.Result result = service.process(request);

        assertEquals(
                new ReservationService.Result("Недостатньо місць", 0, "", 0),
                result
        );
        verifyNoInteractions(terrace, reservations);
    }
}
