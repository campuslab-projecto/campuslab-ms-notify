package cl.duoc.campuslab.notify.monitor;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@Service
public class NotificationHistoryService {

    private static final int MAX_EVENTS = 200;

    private final Deque<NotificationRecord> history = new ArrayDeque<>();

    public synchronized void record(
            String consumer,
            String result,
            BookingEventMessage event,
            String detail
    ) {
        NotificationRecord record = new NotificationRecord(
                consumer,
                result,
                event.getBookingId(),
                event.getStatus(),
                event.getType(),
                event.getMessage(),
                event.getEventId(),
                event.getTraceId(),
                event.getCorrelationId(),
                event.getTimestamp(),
                LocalDateTime.now(),
                detail
        );

        history.addFirst(record);

        while (history.size() > MAX_EVENTS) {
            history.removeLast();
        }
    }

    public synchronized List<NotificationRecord> getHistory() {
        return new ArrayList<>(history);
    }

    public record NotificationRecord(
            String consumer,
            String result,
            Long bookingId,
            String status,
            String type,
            String message,
            String eventId,
            String traceId,
            String correlationId,
            LocalDateTime eventTimestamp,
            LocalDateTime processedAt,
            String detail
    ) {}
}