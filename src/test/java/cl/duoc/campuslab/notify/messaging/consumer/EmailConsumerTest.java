package cl.duoc.campuslab.notify.messaging.consumer;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import cl.duoc.campuslab.notify.monitor.NotificationHistoryService;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.mockito.Mockito.*;

class EmailConsumerTest {

    @Test
    void sendsAckAndRecordsHistoryWhenProcessingSucceeds() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        EmailConsumer consumer = new EmailConsumer(historyService);

        BookingEventMessage event = new BookingEventMessage();
        event.setBookingId(1L);
        event.setStatus("APROBADA");
        event.setType("BOOKING_STATUS_CHANGED");
        event.setMessage("Evento de prueba");

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(123L);

        Message message = new Message(new byte[0], properties);

        Channel channel = mock(Channel.class);

        consumer.consumeEmail(event, message, channel);

        verify(channel).basicAck(123L, false);
        verify(channel, never()).basicNack(
                anyLong(),
                anyBoolean(),
                anyBoolean()
        );

        verify(historyService).record(
                eq("EMAIL"),
                eq("ACK"),
                same(event),
                anyString()
        );
    }

    @Test
    void sendsNackWhenProcessingFails() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        EmailConsumer consumer =
                new EmailConsumer(historyService);

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(890L);

        Message message = new Message(new byte[0], properties);
        Channel channel = mock(Channel.class);

        // Error simulado mediante evento nulo.
        consumer.consumeEmail(null, message, channel);

        verify(channel, never()).basicAck(
                anyLong(),
                anyBoolean()
        );

        verify(channel).basicNack(890L, false, false);

        verify(historyService).record(
                eq("EMAIL"),
                eq("NACK"),
                isNull(),
                anyString()
        );
    }
}
