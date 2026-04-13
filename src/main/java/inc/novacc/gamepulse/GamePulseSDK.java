package inc.novacc.gamepulse;

public class GamePulseSDK {

    private static GamePulseSDK INSTANCE;

    private final GamePulsePlugin plugin;

    public GamePulseSDK(GamePulsePlugin plugin) {
        this.plugin = plugin;
        INSTANCE = this;
    }

    public static GamePulseSDK getInstance() {
        return INSTANCE;
    }

    public void register(String apiKey) {
        this.plugin.getLogger().info("New project registered: " + apiKey);

        // send to vacuum with no events, to verify api key
    }

}
