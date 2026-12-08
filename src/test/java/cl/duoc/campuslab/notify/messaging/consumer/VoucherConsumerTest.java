package cl.duoc.campuslab.notify.messaging.consumer;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import cl.duoc.campuslab.notify.monitor.NotificationHistoryService;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class VoucherConsumerTest {

    @Test
    void sendsAckAndRecordsHistoryWhenProcessingSucceeds() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        VoucherConsumer consumer = new VoucherConsumer(historyService);

        BookingEventMessage event = new BookingEventMessage();
        event.setBookingId(1L);
        event.setStatus("DEVUELTA");
        event.setType("BOOKING_STATUS_CHANGED");
        event.setMessage("Evento de prueba");

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(456L);

        Message message = new Message(new byte[0], properties);
        Channel channel = mock(Channel.class);

        consumer.consumeVoucher(event, message, channel);

        verify(channel).basicAck(456L, false);

        verify(channel, never()).basicNack(
                anyLong(),
                anyBoolean(),
                anyBoolean()
        );

        verify(historyService).record(
                eq("VOUCHER"),
                eq("ACK"),
                same(event),
                eq("Voucher procesado correctamente.")
        );
    }

    @Test
    void sendsNackWhenProcessingFails() throws Exception {

        NotificationHistoryService historyService =
                mock(NotificationHistoryService.class);

        VoucherConsumer consumer =
                new VoucherConsumer(historyService);

        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(891L);

        Message message = new Message(new byte[0], properties);
        Channel channel = mock(Channel.class);

        // Error simulado mediante evento nulo.
        consumer.consumeVoucher(null, message, channel);

        verify(channel, never()).basicAck(
                anyLong(),
                anyBoolean()
        );

        verify(channel).basicNack(891L, false, false);

        verify(historyService).record(
                eq("VOUCHER"),
                eq("NACK"),
                isNull(),
                anyString()
        );
    }
}
