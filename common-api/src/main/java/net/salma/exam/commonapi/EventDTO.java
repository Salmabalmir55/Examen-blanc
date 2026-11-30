package net.salma.exam.commonapi;

import java.time.Instant;

/**
 * Vue d'un événement de l'event store (journal d'un agrégat).
 */
public record EventDTO(long sequenceNumber, String type, Instant timestamp, Object payload) {
}
