package inc.novacc.gamepulse;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GamePulseSDK {

    private static GamePulseSDK INSTANCE;

    @Getter
    private final GamePulsePlugin plugin;

    @Getter
    private final String remoteUrl;

    static void initSdk(GamePulsePlugin plugin, String remoteUrl) {
        INSTANCE = new GamePulseSDK(plugin, remoteUrl);
    }

    public static GamePulseSDK getInstance() {
        assert INSTANCE != null;

        return INSTANCE;
    }

    public GamePulse register(String apiKey) {
        this.plugin.getLogger().info("New project registered: " + apiKey);

        // TODO: ideally one global
        EventQueue eventQueue = new EventQueue(this);

        GamePulse instance = new GamePulse(apiKey, eventQueue);
        instance.sendEventsSync(new ArrayList<>());

        return instance;
    }

}
