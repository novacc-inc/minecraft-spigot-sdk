package inc.novacc.gamepulse.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class ChatUtil {

    private ChatUtil() {}

    private static final String GAMEPULSE_PREFIX = "&7[&fGame&aPulse&7]&r ";

    public static void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', GAMEPULSE_PREFIX + message));
    }
}
