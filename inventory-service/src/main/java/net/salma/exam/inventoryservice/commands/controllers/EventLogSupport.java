package net.salma.exam.inventoryservice.commands.controllers;

import net.salma.exam.commonapi.EventDTO;
import org.axonframework.eventsourcing.eventstore.EventStore;

import java.util.List;

final class EventLogSupport {

    private EventLogSupport() {
    }

    static List<EventDTO> read(EventStore eventStore, String aggregateId) {
        return eventStore.readEvents(aggregateId).asStream()
                .map(event -> new EventDTO(event.getSequenceNumber(), event.getPayloadType().getSimpleName(),
                        event.getTimestamp(), event.getPayload()))
                .toList();
    }
}
