package inc.novacc.gamepulse.events;

import inc.novacc.gamepulse.GamePulseCustomEvent;
import lombok.Data;

import java.util.UUID;

@Data
public class SessionEndEvent implements GamePulseCustomEvent {

    private final UUID playerUuid;
    private final String quitMessage;
    private final long durationSeconds;

    public String getEventType() {
        return "session_end";
    }
}
