package inc.novacc.gamepulse.models;

import lombok.Data;

import java.time.Instant;

@Data
public class GamePulseEvent<T> {

    private final String eventType;
    private final T data;
    private final Instant createdAt;

}
