package it.bitrule.hermonia.command;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.components.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;

public final class FreePrefixCommand extends Command {

    public FreePrefixCommand(String name, String description) {
        super(name, description);
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextFormat.RED + "This command can only be executed by a player");

            return true;
        }

        String freeTag = Hermonia.getInstance().getConfig().getString("free-tag");
        if (freeTag == null) {
            sender.sendMessage(TextFormat.RED + "The free tag has not been set yet");

            return true;
        }

        TagModel tagModel = TagRegistry.getInstance().getUnsafeTag(freeTag);
        if (tagModel == null) {
            sender.sendMessage(TextFormat.RED + "The free tag does not exist");

            return true;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(((Player) sender).getLoginChainData().getXUID());
        if (profileModel == null) {
            sender.sendMessage(TextFormat.RED + "You have not been registered yet");

            return true;
        }

        if (profileModel.getUnlockedTags().contains(freeTag.toLowerCase())) {
            sender.sendMessage(TextFormat.RED + "You already have unlocked this tag!");

            return true;
        }

        profileModel.getUnlockedTags().add(freeTag.toLowerCase());

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        sender.sendMessage(TextFormat.GREEN + "You have unlocked the tag " + tagModel.getName());

        return true;
    }
}