package inc.novacc.gamepulse;

import inc.novacc.gamepulse.commands.FlushCommand;
import inc.novacc.gamepulse.exceptions.GamePulseRegisterException;
import inc.novacc.gamepulse.listeners.PlayerListener;
import inc.novacc.gamepulse.models.GamePulseEvent;
import inc.novacc.gamepulse.persist.Config;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class GPPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        super.onEnable();

        this.getLogger().info("Starting plugin");

        Config config = new Config(this, "config.yml");
        config.init();

        if (!initSdk(config)) {
            this.getLogger().severe("Invalid configuration, can't initialize GamePulse");
            this.getPluginLoader().disablePlugin(this);
            return;
        }

        this.registerEvent(new PlayerListener(this));
        this.getCommand("gpflush").setExecutor(new FlushCommand());

        this.getLogger().info("Plugin started");

        this.initDefaultProject(config);
    }

    private boolean initSdk(Config config) {
        String remote = config.getString("remote");
        if (remote == null || remote.trim().isEmpty()) {
            return false;
        }

        GamePulseSDK.initSdk(this, remote.trim());

        return true;
    }

    private void initDefaultProject(Config config) {
        boolean defaultEnabled = config.getBoolean("default-project.enabled", false);
        if (!defaultEnabled) {
            this.getLogger().info("Default project is disabled");
            return;
        }

        String apiKey = config.getString("default-project.api-key");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            this.getLogger().warning("Default project is enabled, but an invalid api key was specified");
            return;
        }

        try {
            GamePulse gamePulse = GamePulseSDK.getInstance().register(apiKey.trim());
            gamePulse.listenForDefaultEvents();
            this.getLogger().info("Default project initialized");
        } catch (GamePulseRegisterException ignored) {
            this.getLogger().warning("Failed to initialize with the default project, check your API key");
        }
    }

    public void scheduleDefault(GamePulseEvent<?>... events) {
        GamePulseSDK.getInstance().scheduleDefaultEvents(events);
    }

    private void registerEvent(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        GamePulseSDK sdk = GamePulseSDK.getInstance();

        sdk.flushAllSync();
        sdk.close();
        super.onDisable();
    }
}
