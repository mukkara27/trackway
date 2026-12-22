package com.trackway.api.controller;



import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;


import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/v1/locations")
@CrossOrigin(origins = "*")
public class LocationStreamController {

    public record GeoCoordinatePush(
        String id,
        String deviceId,
        double latitude,
        double longitude,
        double speedKmh,
        int headingDeg,
        double accuracyMeters,
        String timestamp
    ) {}

    public record PushPayload(
        String deviceId,
        double latitude,
        double longitude,
        double speedKmh,
        int headingDeg,
        double accuracyMeters
    ) {}

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final List<GeoCoordinatePush> history = new CopyOnWriteArrayList<>();

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamCoordinates() {
    	System.out.println("STREAMING DATA");
    	
        SseEmitter emitter = new SseEmitter(0L); // No timeout for live tracking
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((ex) -> emitters.remove(emitter));

        if (!history.isEmpty()) {
            try {
                GeoCoordinatePush latest = history.get(history.size() - 1);
                emitter.send(SseEmitter.event()
                    .name("location-update")
                    .data(latest));
            } catch (IOException e) {
                emitters.remove(emitter);
            }
        }
        return emitter;
    }

    @GetMapping("/latest")
    public Map<String, Object> getLatestAndTrail() {
        GeoCoordinatePush latest = history.isEmpty() ? null : history.get(history.size() - 1);
        return Map.of(
            "latest", latest == null ? Map.of() : latest,
            "history", history
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GeoCoordinatePush pushCoordinate(@RequestBody PushPayload payload) {
        GeoCoordinatePush coord = new GeoCoordinatePush(
            UUID.randomUUID().toString(),
            payload.deviceId() != null ? payload.deviceId() : "FLEET-UNIT-04",
            payload.latitude(),
            payload.longitude(),
            payload.speedKmh(),
            payload.headingDeg(),
            payload.accuracyMeters() > 0 ? payload.accuracyMeters() : 5.0,
            Instant.now().toString()
        );

        history.add(coord);
        if (history.size() > 100) {
            history.remove(0);
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                    .name("location-update")
                    .data(coord));
            } catch (IOException ex) {
                emitters.remove(emitter);
            }
        }
        return coord;
    }
}

