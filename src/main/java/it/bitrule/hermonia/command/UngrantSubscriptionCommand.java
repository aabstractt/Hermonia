package it.bitrule.hermonia.command;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.stray.common.utils.date.DateUtils;

public class UngrantSubscriptionCommand extends Command {

    public UngrantSubscriptionCommand() {
        super("ungrantsub", "Ungrants a subscription to a player", "/ungrantsub <player>");
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!sender.hasPermission("hermonia.command.grantsub")) {
            sender.sendMessage(TextFormat.RED + "You do not have permission to grant a subscription to a player");

            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(TextFormat.RED + "Usage: " + this.getUsage());

            return true;
        }

        Player target = Server.getInstance().getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(TextFormat.RED + "Player not found");

            return true;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(target.getLoginChainData().getXUID());
        if (profileModel == null) {
            sender.sendMessage(TextFormat.RED + "Player not found");
        } else if (profileModel.getSubscriptionEndDate() == null || System.currentTimeMillis() > DateUtils.parseDate(profileModel.getSubscriptionEndDate())) {
            sender.sendMessage(TextFormat.RED + "Player does not have a subscription");
        } else {
            profileModel.setSubscriptionEndDate(null);
            sender.sendMessage(TextFormat.GREEN + "Subscription ungranted to " + target.getName());
        }

        return true;
    }
}
