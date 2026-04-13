package inc.novacc.gamepulse;

import inc.novacc.gamepulse.events.PlayerListener;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class GamePulsePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        super.onEnable();

        getLogger().info("Starting plugin");
        new GamePulseSDK(this);

        registerEvent(new PlayerListener(this));
    }

    private void registerEvent(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}