package ru.antonov.analytics_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.antonov.analytics_service.common.TicketPurchasedLog;
import ru.antonov.kafka.events.TicketPurchased;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@Slf4j
public class FileService {
    @Value("${spring.application.stats-file-abs-path}")
    private String statsFileAbsPath;

    public void writeTicketPurchasedLogToFile(TicketPurchased event) {
        String log = String.format(
                "%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                event.getUser().getId(),
                event.getUser().getSurname(),
                event.getUser().getName(),
                event.getUser().getPatronymic(),

                event.getCruise().getId(),
                event.getCruise().getNumber(),
                event.getCruise().getStatus(),

                event.getTicketId(),
                event.getPurchasedAt(),
                event.getDepartureStationName(),
                event.getArrivalStationName(),
                event.getFare(),
                "PURCHASED"
        );

        try {
            Files.writeString(
                    Path.of(statsFileAbsPath),
                    log,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            FileService.log.error("Ошибка записи события {} в файл {}", event, statsFileAbsPath);
            throw new RuntimeException("Ошибка записи события покупки билета в файл", e);
        }
    }

    public List<TicketPurchasedLog> findTicketPurchasedLogsByDateRange(LocalDateTime fromDate, LocalDateTime toDate) {

        try (Stream<String> logs = Files.lines(Path.of(statsFileAbsPath))) {

            return logs
                    .map(l -> {
                                String[] parts = l.split(",");
                                return TicketPurchasedLog
                                        .builder()
                                        .userId(UUID.fromString(parts[0]))
                                        .userSurname(parts[1])
                                        .userName(parts[2])
                                        .userPatronymic(parts[3])
                                        .cruiseId(UUID.fromString(parts[4]))
                                        .cruiseNumber(parts[5])
                                        .cruiseStatus(parts[6])
                                        .ticketId(UUID.fromString(parts[7]))
                                        .purchasedAt(LocalDateTime.parse(parts[8]))
                                        .departureStationName(parts[9])
                                        .arrivalStationName(parts[10])
                                        .fare(Float.valueOf(parts[11]))
                                        .ticketStatus(parts[12])
                                        .build();
                            }
                    )
                    .filter(stat ->
                            !stat.getPurchasedAt().isBefore(fromDate) && !stat.getPurchasedAt().isAfter(toDate)
                    )
                    .toList();

        } catch (IOException e) {
            log.error("Ошибка чтения файла в findTickerPurchasedLogsByDateRange {}", statsFileAbsPath);
            throw new RuntimeException("Ошибка чтения файла статистики", e);
        }
    }

    public void changeSetTicketStatusToReturned(UUID ticketId) {
        try (Stream<String> logs = Files.lines(Path.of(statsFileAbsPath))) {
            List<String> updatedLogs = new ArrayList<>();

            logs.forEach(l -> {
                        String[] parts = l.split(",");
                        if (parts[7].equals(ticketId.toString())) {
                            parts[12] = "RETURNED";
                        }
                        updatedLogs.add(String.join(",", parts));
                    }
            );

            Files.write(
                    Path.of(statsFileAbsPath),
                    updatedLogs,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

        } catch (IOException ex) {
            log.error("Ошибка чтения файла в changeSetTicketStatusToReturned {}", statsFileAbsPath);
            throw new RuntimeException("Ошибка чтения файла статистики", ex);
        }
    }
}
