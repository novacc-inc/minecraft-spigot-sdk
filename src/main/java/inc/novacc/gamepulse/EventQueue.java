package inc.novacc.gamepulse;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import inc.novacc.gamepulse.models.GamePulseEvent;
import inc.novacc.gamepulse.models.VacuumRequest;
import inc.novacc.gamepulse.util.GsonInstantAdapter;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@AllArgsConstructor
class EventQueue {

    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Instant.class, new GsonInstantAdapter())
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create();

    private final GamePulseSDK sdk;

    // TODO:
    @SneakyThrows
    boolean sendEventsSync(String apiKey, List<GamePulseEvent<?>> events) {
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

        // TODO:

        return status == 200;
    }

}
