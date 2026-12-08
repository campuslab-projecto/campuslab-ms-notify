package cl.duoc.campuslab.notify.messaging.consumer;

import cl.duoc.campuslab.notify.messaging.dto.BookingEventMessage;
import cl.duoc.campuslab.notify.monitor.NotificationHistoryService;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PrepConsumer {

    private final NotificationHistoryService historyService;

    public PrepConsumer(NotificationHistoryService historyService) {
        this.historyService = historyService;
    }

    @RabbitListener(
            queues = "${campuslab.rabbitmq.queues.prep}",
            ackMode = "MANUAL"
    )
    public void consumePrep(
            BookingEventMessage event,
            Message message,
            Channel channel
    ) throws IOException {

        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            System.out.println("PREP recibido:");
            System.out.println("Reserva ID: " + event.getBookingId());
            System.out.println("Estado: " + event.getStatus());
            System.out.println("Tipo: " + event.getType());
            System.out.println("Mensaje: " + event.getMessage());
            System.out.println("Event ID: " + event.getEventId());
            System.out.println("Trace ID: " + event.getTraceId());
            System.out.println("Correlation ID: " + event.getCorrelationId());
            System.out.println("Timestamp: " + event.getTimestamp());

        } catch (Exception processingError) {

            System.err.println(
                    "Error procesando Ticket: " + processingError.getMessage()
            );

            // No confirmar como exitoso un procesamiento que fallo.
            // Si el NACK falla, dejar que la excepcion se propague al contenedor.
            channel.basicNack(deliveryTag, false, false);

            System.err.println("NACK enviado. Mensaje derivado a DLQ.");
            saveHistory("NACK", event, processingError.getMessage());
            return;
        }

        // La confirmacion se realiza fuera del bloque de procesamiento.
        // Si falla el ACK, no intentar enviar un NACK sobre el mismo mensaje.
        channel.basicAck(deliveryTag, false);

        System.out.println("Ticket procesado correctamente. ACK enviado.");
        saveHistory("ACK", event, "Ticket procesado correctamente.");
    }

    private void saveHistory(
            String result,
            BookingEventMessage event,
            String detail
    ) {
        try {
            historyService.record("PREP", result, event, detail);
        } catch (Exception e) {
            System.err.println(
                    "No se pudo registrar historial PREP: " + e.getMessage()
            );
        }
    }
}