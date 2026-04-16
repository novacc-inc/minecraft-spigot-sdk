package inc.novacc.gamepulse.events;

import inc.novacc.gamepulse.GamePulseCustomEvent;
import lombok.Data;

import java.util.UUID;

@Data
public class SessionStartEvent implements GamePulseCustomEvent {

    private final UUID playerUuid;

    @Override
    public String getEventType() {
        return "session_start";
    }
}
