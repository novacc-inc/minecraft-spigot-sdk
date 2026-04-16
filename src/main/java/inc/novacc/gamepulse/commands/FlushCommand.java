package inc.novacc.gamepulse.commands;

import inc.novacc.gamepulse.GamePulseSDK;
import inc.novacc.gamepulse.util.ChatUtil;
import lombok.AllArgsConstructor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

@AllArgsConstructor
public class FlushCommand implements CommandExecutor {

    private static final String FLUSH_PERMISSION = "gamepulse.flush";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(FLUSH_PERMISSION)) {
            ChatUtil.sendMessage(sender, "&cNo permissions");
            return false;
        }

        GamePulseSDK.getInstance().flushAll();
        ChatUtil.sendMessage(sender, "&aFlush scheduled");
        return true;
    }
}
