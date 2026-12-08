package cl.duoc.campuslab.notify.messaging.consumer;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import cl.duoc.campuslab.notify.monitor.NotificationHistoryService;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PrepConsumerTest {

    @Test
    void sendsAckAndRecordsHistoryWhenProcessingSucceeds() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        PrepConsumer consumer = new PrepConsumer(historyService);

        BookingEventMessage event = new BookingEventMessage();
        event.setBookingId(1L);
        event.setStatus("DEVUELTA");
        event.setType("BOOKING_STATUS_CHANGED");
        event.setMessage("Evento de prueba");

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(456L);

        Message message = new Message(new byte[0], properties);
        Channel channel = mock(Channel.class);

        consumer.consumePrep(event, message, channel);

        verify(channel).basicAck(456L, false);

        verify(channel, never()).basicNack(
                anyLong(),
                anyBoolean(),
                anyBoolean()
        );

        verify(historyService).record(
                eq("PREP"),
                eq("ACK"),
                same(event),
                eq("Ticket procesado correctamente.")
        );
    }

    @Test
    void sendsNackWhenProcessingFails() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        PrepConsumer consumer = new PrepConsumer(historyService);

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(789L);

        Message message = new Message(new byte[0], properties);
        Channel channel = mock(Channel.class);

        // Simular error de procesamiento con evento nulo.
        consumer.consumePrep(null, message, channel);

        // El mensaje fallido no debe confirmarse como exitoso.
        verify(channel, never()).basicAck(
                anyLong(),
                anyBoolean()
        );

        // Rechazar sin reencolar: requeue = false.
        verify(channel).basicNack(789L, false, false);

        // Registrar el fallo en el historial.
        verify(historyService).record(
                eq("PREP"),
                eq("NACK"),
                isNull(),
                anyString()
        );
    }
}
