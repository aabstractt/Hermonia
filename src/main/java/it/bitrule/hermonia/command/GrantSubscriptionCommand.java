package it.bitrule.hermonia.command;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import it.bitrule.stray.common.utils.date.DateUtils;

public class GrantSubscriptionCommand extends Command {

    public GrantSubscriptionCommand() {
        super("grantsub", "Grants a subscription to a player", "/grantsub <player> <time>");
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!sender.hasPermission("hermonia.command.grantsub")) {
            sender.sendMessage(TextFormat.RED + "You do not have permission to grant a subscription to a player");

            return true;
        }

        if (args.length < 2) {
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

            return true;
        }

        long output = DateUtils.parseFromInput(args[1]);
        if (output == -1L) {
            sender.sendMessage(TextFormat.RED + "Invalid time format");

            return true;
        }

        profileModel.setSubscriptionEndDate(DateUtils.parseLong(System.currentTimeMillis() + output));
        sender.sendMessage(TextFormat.GREEN + "Subscription granted to " + target.getName() + " until " + DateUtils.parseMillis(output));

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        return true;
    }
}