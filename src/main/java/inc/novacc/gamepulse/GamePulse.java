package inc.novacc.gamepulse;

import inc.novacc.gamepulse.models.GamePulseEvent;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class GamePulse {

    // TODO:

    private final String apiKey;
    private final EventQueue eventQueue;

    public boolean sendEventsSync(List<GamePulseEvent<?>> events) {
        return this.eventQueue.sendEventsSync(apiKey, events);
    }

    public void listenForDefaultEvents() {
        // TODO:
    }

}
