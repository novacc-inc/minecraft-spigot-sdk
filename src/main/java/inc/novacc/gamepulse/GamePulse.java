package inc.novacc.gamepulse;

import inc.novacc.gamepulse.models.GamePulseEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@AllArgsConstructor
public class GamePulse {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();

    @Getter
    private final String apiKey;

    private final GamePulseSDK sdk;
    private final EventQueue eventQueue;

    public void listenForDefaultEvents() {
        sdk.registerForDefaultEvents(this.getApiKey());
    }

    public void scheduleEvents(List<GamePulseEvent<?>> events) {
        scheduleEvents(events.toArray(new GamePulseEvent[0]));
    }

    public void scheduleEvents(GamePulseEvent<?>... events) {
        this.eventQueue.scheduleEvents(this.getApiKey(), events);
    }

    @SuppressWarnings("UnusedReturnValue")
    public boolean flushEventsSync() {
        return this.eventQueue.flushQueueSync(this.getApiKey());
    }

    public void flushEvents() {
        EXECUTOR.execute(this::flushEventsSync);
    }
}
