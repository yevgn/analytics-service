package ru.antonov.analytics_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.antonov.analytics_service.common.TicketPurchasedLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticService {
    private final FileService fileService;

    public Float calculateProfitFromTicketSaleByDateRange(LocalDateTime from, LocalDateTime to) {
        List<TicketPurchasedLog> targetLogs = fileService.findTicketPurchasedLogsByDateRange(from, to);
        return targetLogs.stream()
                .filter(stat ->
                        stat.getCruiseStatus().equals("FINISHED") && stat.getTicketStatus().equals("PURCHASED")
                )
                .map(TicketPurchasedLog::getFare)
                .reduce(0.0f, Float::sum);
    }

    public Float calculateProfitFromTicketSaleByUserIdAndDateRange(UUID userId, LocalDateTime from, LocalDateTime to) {
        List<TicketPurchasedLog> targetLogs = fileService.findTicketPurchasedLogsByDateRange(from, to);
        return targetLogs.stream()
                .filter(stat ->
                        stat.getCruiseStatus().equals("FINISHED") && stat.getTicketStatus().equals("PURCHASED") &&
                                stat.getUserId().equals(userId)
                )
                .map(TicketPurchasedLog::getFare)
                .reduce(0.0f, Float::sum);
    }

    public Map<String, Float> calculateProfitFromTicketSaleGroupByMonth(LocalDateTime from, LocalDateTime to) {
        List<TicketPurchasedLog> targetLogs = fileService.findTicketPurchasedLogsByDateRange(from, to);
        return targetLogs.stream()
                .filter(stat ->
                        stat.getCruiseStatus().equals("FINISHED") && stat.getTicketStatus().equals("PURCHASED")
                )
                .collect(Collectors.toMap(
                        l -> l.getPurchasedAt().getMonth().name(),
                        TicketPurchasedLog::getFare,
                        Float::sum
                ));
    }

}
