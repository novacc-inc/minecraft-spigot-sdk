package inc.novacc.gamepulse.listeners;

import inc.novacc.gamepulse.GPPlugin;
import inc.novacc.gamepulse.events.SessionEndEvent;
import inc.novacc.gamepulse.events.SessionStartEvent;
import inc.novacc.gamepulse.models.GamePulseEvent;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor
public class PlayerListener implements Listener {

    private final GPPlugin plugin;

    private final Map<UUID, Long> playerJoins = new HashMap<>();

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.playerJoins.put(player.getUniqueId(), System.currentTimeMillis());

        this.plugin.scheduleDefault(GamePulseEvent.ofNow(new SessionStartEvent(player.getUniqueId())));
    }

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Long joinTimestamp = playerJoins.remove(player.getUniqueId());

        long duration = joinTimestamp == null
                ? -1
                : TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - joinTimestamp);

        this.plugin.scheduleDefault(
                GamePulseEvent.ofNow(new SessionEndEvent(player.getUniqueId(), event.getQuitMessage(), duration)));
    }
}
