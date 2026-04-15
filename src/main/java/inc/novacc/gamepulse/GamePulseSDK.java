package inc.novacc.gamepulse;

import inc.novacc.gamepulse.exceptions.GamePulseRegisterException;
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

    public GamePulse register(String apiKey) throws GamePulseRegisterException {
        // TODO: ideally one global
        EventQueue eventQueue = new EventQueue(this);

        GamePulse instance = new GamePulse(apiKey, eventQueue);

        boolean success = instance.sendEventsSync(new ArrayList<>());

        if (!success) {
            throw new GamePulseRegisterException();
        }

        return instance;
    }

}
