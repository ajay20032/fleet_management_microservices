package com.fleetbooking.booking.events;

import com.fleetbooking.booking.dto.BookingStatusEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Fan-out hub for booking status changes, scoped to this service instance.
 * Fine for a single instance; for multiple booking-service instances behind
 * the gateway, back this with Redis pub/sub so every instance's subscribers
 * get notified regardless of which instance handled the status change.
 */
@Component
public class BookingEventPublisher {

    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        return emitter;
    }

    public void publish(BookingStatusEvent event) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(event);
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
    }
}
