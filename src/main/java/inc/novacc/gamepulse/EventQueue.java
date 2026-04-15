package inc.novacc.gamepulse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import inc.novacc.gamepulse.models.GamePulseEvent;
import inc.novacc.gamepulse.models.VacuumRequest;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

@AllArgsConstructor
class EventQueue {

    private static final Gson gson = new GsonBuilder().create();

    private final GamePulseSDK sdk;

    // TODO:
    @SneakyThrows
    void sendEventsSync(String apiKey, List<GamePulseEvent<?>> events) {
        URL url = new URL(sdk.getRemoteUrl());
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setDoOutput(true);

        connection.setRequestMethod("POST");

        connection.setRequestProperty("Content-Type", "application/json");

        VacuumRequest request = new VacuumRequest(apiKey, events);
        String requestJson = gson.toJson(request);
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestJson.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // TODO
    }

}
