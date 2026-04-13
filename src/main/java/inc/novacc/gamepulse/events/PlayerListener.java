package inc.novacc.gamepulse.events;

import inc.novacc.gamepulse.GamePulsePlugin;
import lombok.AllArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@AllArgsConstructor
public class PlayerListener implements Listener {

    private final GamePulsePlugin plugin;

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
    }

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
    }

}
