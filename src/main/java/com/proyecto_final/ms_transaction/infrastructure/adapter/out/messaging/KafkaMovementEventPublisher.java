package com.proyecto_final.ms_transaction.infrastructure.adapter.out.messaging;

import com.proyecto_final.ms_transaction.infrastructure.adapter.out.messaging.dto.MovementEventMessage;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publica el evento de movimiento tras cada operación confirmada (depósito, retiro,
 * pago, consumo, transferencia). Un fallo al publicar se registra pero no revierte
 * la transacción ya persistida: el evento es una notificación de lo ya ocurrido,
 * no parte de la transacción de negocio.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaMovementEventPublisher {

    private final KafkaTemplate<String, MovementEventMessage> kafkaTemplate;

    @Value("${transaction.kafka.movement-topic}")
    private String movementTopic;

    public Completable publish(final MovementEventMessage message) {
        return Single.fromCompletionStage(
                        kafkaTemplate.send(movementTopic, message.movementId(), message))
                .ignoreElement()
                .onErrorResumeNext(error -> {
                    log.warn("No se pudo publicar el evento de movimiento [movementId={}]", message.movementId(), error);
                    return Completable.complete();
                });
    }
}