package cl.duoc.campuslab.notify.monitor;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationHistoryServiceTest {

    private NotificationHistoryService service;

    @BeforeEach
    void setUp() {
        service = new NotificationHistoryService();
    }

    private BookingEventMessage createEvent(long bookingId) {
        BookingEventMessage event = new BookingEventMessage();
        event.setBookingId(bookingId);
        event.setStatus("APROBADA");
        event.setType("BOOKING_STATUS_CHANGED");
        event.setMessage("Evento de prueba");
        return event;
    }

    @Test
    void historyStartsEmpty() {
        assertTrue(service.getHistory().isEmpty());
    }

    @Test
    void recordsEventsCorrectly() {
        service.record(
                "EMAIL",
                "ACK",
                createEvent(1L),
                "Procesado correctamente"
        );

        List<NotificationHistoryService.NotificationRecord> history =
                service.getHistory();

        assertEquals(1, history.size());
        assertEquals("EMAIL", history.get(0).consumer());
        assertEquals("ACK", history.get(0).result());
        assertEquals(1L, history.get(0).bookingId());
        assertEquals("APROBADA", history.get(0).status());
    }

    @Test
    void newestEventAppearsFirst() {
        service.record("EMAIL", "ACK", createEvent(1L), "Primero");
        service.record("PREP", "ACK", createEvent(2L), "Segundo");

        List<NotificationHistoryService.NotificationRecord> history =
                service.getHistory();

        assertEquals(2, history.size());
        assertEquals(2L, history.get(0).bookingId());
        assertEquals(1L, history.get(1).bookingId());
    }

    @Test
    void historyKeepsMaximum200Records() {
        for (long i = 1; i <= 250; i++) {
            service.record(
                    "EMAIL",
                    "ACK",
                    createEvent(i),
                    "Evento " + i
            );
        }

        List<NotificationHistoryService.NotificationRecord> history =
                service.getHistory();

        assertEquals(200, history.size());
        assertEquals(250L, history.get(0).bookingId());
        assertEquals(51L, history.get(199).bookingId());
    }
}