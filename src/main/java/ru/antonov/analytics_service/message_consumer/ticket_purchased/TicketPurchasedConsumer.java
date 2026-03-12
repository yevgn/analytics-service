package ru.antonov.analytics_service.message_consumer.ticket_purchased;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import ru.antonov.analytics_service.service.FileService;
import ru.antonov.kafka.events.TicketPurchased;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketPurchasedConsumer {
    private final FileService fileService;

    @KafkaListener(
            topics = "ticket-purchase-topic",
            groupId = "analytic-service",
            containerFactory = "ticketPurchasedKafkaListenerContainerFactory"
    )
    public void handleTicketPurchasedEvent(
            @Payload TicketPurchased event,
            @Header(KafkaHeaders.OFFSET) Long offset,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            Acknowledgment acknowledgment
    ){
        try{
            fileService.writeTicketPurchasedLogToFile(event);

            log.info("Получено и записано в файл событие ticket_purchased: ticket_id = {}, offset {}, partition = {}",
                    event.getTicketId(), offset, partition);

            acknowledgment.acknowledge();
        } catch (Exception e){
            log.error("Ошибка при обработке события ticket_purchased: {}", e.getMessage(), e);
        }
    }
}

