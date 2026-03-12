package ru.antonov.analytics_service.message_consumer.ticket_returned;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import ru.antonov.analytics_service.service.FileService;
import ru.antonov.kafka.events.TicketReturned;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketReturnedConsumer {
    private final FileService fileService;

    @KafkaListener(
            topics = "ticket-return-topic",
            groupId = "analytics-service",
            containerFactory = "ticketReturnedKafkaListenerContainerFactory"
    )
    public void handleTicketReturnedEvent(
            @Payload TicketReturned event,
            @Header(KafkaHeaders.OFFSET) Long offset,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            Acknowledgment acknowledgment
    ){
        try{
            log.info("Получено событие ticket_returned: ticket_id = {}, offset {}, partition = {}",
                    event.getTicketId(), offset, partition);

            fileService.changeSetTicketStatusToReturned(event.getTicketId());

            acknowledgment.acknowledge();
        } catch (Exception e){
            log.error("Ошибка при обработке события ticket_returned: {}", e.getMessage(), e);
        }
    }
}
