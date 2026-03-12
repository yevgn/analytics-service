package ru.antonov.analytics_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.antonov.analytics_service.service.AnalyticService;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
@Slf4j
@Validated
public class AnalyticController {
    private final AnalyticService analyticService;

    @GetMapping("/calculate-overall-profit")
    public ResponseEntity<Float> calculateOverallProfit(
            @RequestParam("from_date") LocalDateTime from,
            @RequestParam("to_date") LocalDateTime to
    ) {
        return ResponseEntity.ok(analyticService.calculateProfitFromTicketSaleByDateRange(from, to));
    }

    @GetMapping("/calculate-profit-group-by-month")
    public ResponseEntity<Map<String, Float>> calculateProfitGroupByMonth(
            @RequestParam("from_date") LocalDateTime from,
            @RequestParam("to_date") LocalDateTime to
    ){
        return ResponseEntity.ok(analyticService.calculateProfitFromTicketSaleGroupByMonth(from, to));
    }

    @GetMapping("/calculate-profit-by-user/{userId}")
    public ResponseEntity<Float> calculateProfitByUser(
            @PathVariable UUID userId,
            @RequestParam("from_date") LocalDateTime from,
            @RequestParam("to_date") LocalDateTime to
    ) {
        return ResponseEntity.ok(analyticService.calculateProfitFromTicketSaleByUserIdAndDateRange(userId, from, to));
    }


}
