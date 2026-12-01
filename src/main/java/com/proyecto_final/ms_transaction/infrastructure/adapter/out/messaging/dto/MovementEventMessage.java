package com.proyecto_final.ms_transaction.infrastructure.adapter.out.messaging.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Forma del evento publicado tras cada movimiento registrado. Debe coincidir
 * exactamente con el MovementEventMessage que consume ms-report.
 */
public record MovementEventMessage(
        String movementId,
        String productId,
        String productType,
        String cardId,
        String movementType,
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        Instant occurredAt) {
}
