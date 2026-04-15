package inc.novacc.gamepulse;

import inc.novacc.gamepulse.events.PlayerListener;
import inc.novacc.gamepulse.persist.Config;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class GamePulsePlugin extends JavaPlugin {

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

        this.initDefaultProject(config);

        this.registerEvent(new PlayerListener(this));

        this.getLogger().info("Plugin started");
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

        GamePulse gamePulse = GamePulseSDK.getInstance().register(apiKey.trim());
        gamePulse.listenForDefaultEvents();
        this.getLogger().info("Default project initialized");
    }

    private void registerEvent(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}