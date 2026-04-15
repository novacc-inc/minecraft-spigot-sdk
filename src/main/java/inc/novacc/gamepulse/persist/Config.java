package inc.novacc.gamepulse.persist;

import inc.novacc.gamepulse.GamePulsePlugin;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class Config extends YamlConfiguration {

    private final GamePulsePlugin plugin;
    private final File configFile;

    public Config(GamePulsePlugin plugin, String configName) {
        this(plugin, new File(plugin.getDataFolder(), configName));
    }

    public Config(GamePulsePlugin plugin, File file) {
        this.plugin = plugin;
        this.configFile = file;
    }

    public void init() {
        if (!this.configFile.exists()) {
            boolean ignored = this.configFile.getParentFile().mkdirs();
            this.plugin.saveResource(this.configFile.getName(), false);
        }

        try {
            super.load(this.configFile);
        } catch (IOException | InvalidConfigurationException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Failed to load configuration: " + this.configFile.getName(), e);
        }
    }

    public void reload() {
        init();
    }

}