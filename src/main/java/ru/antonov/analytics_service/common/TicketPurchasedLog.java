package ru.antonov.analytics_service.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TicketPurchasedLog {
    private UUID userId;
    private String userSurname;
    private String userName;
    private String userPatronymic;

    private UUID cruiseId;
    private String cruiseNumber;
    private String cruiseStatus;

    private UUID ticketId;
    private Float fare;
    private LocalDateTime purchasedAt;
    private String departureStationName;
    private String arrivalStationName;
    private String ticketStatus;
}
