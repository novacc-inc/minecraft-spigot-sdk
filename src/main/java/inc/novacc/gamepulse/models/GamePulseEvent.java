package inc.novacc.gamepulse.models;

import inc.novacc.gamepulse.GamePulseCustomEvent;
import lombok.Data;

import java.time.Instant;

@Data
public class GamePulseEvent<T> {

    private final String eventType;
    private final T data;
    private final Instant capturedAt;

    public static <E extends GamePulseCustomEvent> GamePulseEvent<E> ofNow(E data) {
        return new GamePulseEvent<E>(data.getEventType(), data, Instant.now());
    }

    public static <E extends GamePulseCustomEvent> GamePulseEvent<E> at(Instant createdAt, E data) {
        return new GamePulseEvent<E>(data.getEventType(), data, createdAt);
    }
}
