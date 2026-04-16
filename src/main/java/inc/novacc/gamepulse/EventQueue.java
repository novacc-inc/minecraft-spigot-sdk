package inc.novacc.gamepulse;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import inc.novacc.gamepulse.models.GamePulseEvent;
import inc.novacc.gamepulse.models.VacuumRequest;
import inc.novacc.gamepulse.util.GsonInstantAdapter;
import lombok.AllArgsConstructor;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

@AllArgsConstructor
class EventQueue implements AutoCloseable {

    private static final int FLUSH_PERIOD_SECONDS = 5 * 60;
    private static final int MAX_FLUSH_EVENTS = 10240;

    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Instant.class, new GsonInstantAdapter())
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    private final ReentrantLock flushLock = new ReentrantLock();

    // if explicitly flushed with a method or because more than `MAX_FLUSH_EVENTS` were obtained,
    //  the periodic flush will not run because now - lastRun < FLUSH_PERIOD_SECONDS
    private final AtomicLong lastRun = new AtomicLong(System.currentTimeMillis());

    private final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor();

    private final GamePulseSDK sdk;
    private final Map<String, LinkedBlockingQueue<GamePulseEvent<?>>> queueMap = new ConcurrentHashMap<>();

    void setupPeriodicFlush() {
        EXECUTOR.scheduleWithFixedDelay(
                () -> {
                    long now = System.currentTimeMillis();
                    long prev = lastRun.getAndSet(now);
                    if (now - prev < FLUSH_PERIOD_SECONDS) return;

                    flushLock.lock();
                    try {
                        for (String key : queueMap.keySet()) this.flushQueueSync(key, false);
                    } finally {
                        flushLock.unlock();
                    }
                },
                FLUSH_PERIOD_SECONDS,
                FLUSH_PERIOD_SECONDS,
                TimeUnit.SECONDS);
    }

    void scheduleEvents(String apiKey, GamePulseEvent<?>... events) {
        LinkedBlockingQueue<GamePulseEvent<?>> queue =
                this.queueMap.computeIfAbsent(apiKey, (ignored) -> new LinkedBlockingQueue<>());

        for (GamePulseEvent<?> event : events) {
            queue.offer(event);
        }
    }

    boolean sendEventsSync(String apiKey, List<GamePulseEvent<?>> events) {
        try {
            URL url = new URL(sdk.getRemoteUrl() + "/vacuum");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);

            connection.setRequestMethod("POST");

            connection.setRequestProperty("Content-Type", "application/json");

            VacuumRequest request = new VacuumRequest(apiKey, events);
            String requestJson = gson.toJson(request);

            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(requestJson.getBytes(StandardCharsets.UTF_8));
            }

            int status = connection.getResponseCode();

            return status == 200;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("UnusedReturnValue")
    boolean flushAllSync() {
        this.lastRun.set(System.currentTimeMillis());

        for (String key : queueMap.keySet()) {
            if (!this.flushQueueSync(key, false)) return false;
        }

        return true;
    }

    boolean flushQueueSync(String apiKey) {
        return this.flushQueueSync(apiKey, true);
    }

    private boolean flushQueueSync(String apiKey, boolean setLastRun) {
        if (setLastRun) lastRun.set(System.currentTimeMillis());
        this.flushLock.lock();

        try {
            LinkedBlockingQueue<GamePulseEvent<?>> queue = queueMap.get(apiKey);

            List<GamePulseEvent<?>> eventsToSend = new ArrayList<>(Math.min(MAX_FLUSH_EVENTS, queue.size()));

            while (!queue.isEmpty()) {
                queue.drainTo(eventsToSend);

                if (!this.sendEventsSync(apiKey, eventsToSend)) return false;
            }

            return true;
        } finally {
            this.flushLock.unlock();
        }
    }

    @Override
    public void close() {
        this.EXECUTOR.shutdown();
    }
}
