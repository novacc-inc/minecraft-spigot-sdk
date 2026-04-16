package inc.novacc.gamepulse;

import inc.novacc.gamepulse.exceptions.GamePulseRegisterException;
import inc.novacc.gamepulse.models.GamePulseEvent;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GamePulseSDK implements AutoCloseable {

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();

    private static GamePulseSDK INSTANCE;

    @Getter
    private final GPPlugin plugin;

    @Getter
    private final String remoteUrl;

    private final HashMap<String, GamePulse> instanceMap = new HashMap<>();
    private final Set<String> defaultEventsProjects = new HashSet<>();
    private final EventQueue eventQueue = new EventQueue(this);

    static void initSdk(GPPlugin plugin, String remoteUrl) {
        INSTANCE = new GamePulseSDK(plugin, remoteUrl);
        INSTANCE.eventQueue.setupPeriodicFlush();
    }

    void registerForDefaultEvents(String apiKey) {
        this.defaultEventsProjects.add(apiKey);
    }

    public static GamePulseSDK getInstance() {
        assert INSTANCE != null;

        return INSTANCE;
    }

    public GamePulse register(String apiKey) throws GamePulseRegisterException {
        boolean success = this.eventQueue.sendEventsSync(apiKey, new ArrayList<>());
        if (!success) throw new GamePulseRegisterException();

        return instanceMap.computeIfAbsent(apiKey, (ignored) -> new GamePulse(apiKey, this, eventQueue));
    }

    public void flushAll() {
        EXECUTOR.execute(this.eventQueue::flushAllSync);
    }

    @SuppressWarnings("UnusedReturnValue")
    boolean flushAllSync() {
        return this.eventQueue.flushAllSync();
    }

    void scheduleDefaultEvents(GamePulseEvent<?> ...events) {
        for (String apikey : this.defaultEventsProjects) {
            GamePulse instance = this.instanceMap.get(apikey);
            if (instance == null) {
                this.plugin.getLogger().warning("Unexpected state, no instance bound to key");
                continue;
            }

            instance.scheduleEvents(events);
        }
    }

    @Override
    public void close() {
        this.eventQueue.close();
    }
}
