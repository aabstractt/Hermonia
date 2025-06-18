package it.bitrule.hermonia.command.killmessage;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.argument.ArgumentWithTarget;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public final class KillMessageUnlockArgument extends ArgumentWithTarget<Player> {

    public KillMessageUnlockArgument() {
        super(
                "unlock",
                new String[0],
                ArgumentSpec.of(
                        "/<label> unlock <player> <message>",
                        Predicates.is(2),
                        ArgumentSpec.target("player"),
                        ArgumentSpec.string(
                                "tag",
                                ProfileRegistry.getInstance()
                                        .getKillMessages()
                                        .toArray(new String[0])
                        )
                ),
                new PermissionSpec("hermonia.tag.unlock", TextFormat.RED + "You don't have the permission to unlock a message")
        );
    }

    @Override
    protected void execute(@NonNull CommandActor commandActor, @Nullable Player target, @NonNull String s, @NonNull String[] args) {
        if (target == null) {
            commandActor.sendMessage(TextFormat.RED + "The player is not online");

            return;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(target.getLoginChainData().getXUID());
        if (profileModel == null) {
            commandActor.sendMessage(TextFormat.RED + "The player has not been registered yet");

            return;
        }

        if (!ProfileRegistry.getInstance().getKillMessages().contains(args[0])) {
            commandActor.sendMessage(TextFormat.RED + "The message " + args[0] + " does not exist");

            return;
        }

        if (profileModel.getUnlockedMessages() == null) profileModel.setUnlockedMessages(new ArrayList<>());
        if (profileModel.getUnlockedMessages().contains(args[0].toLowerCase())) {
            commandActor.sendMessage(TextFormat.RED + "The player has already unlocked this tag");

            return;
        }

        profileModel.getUnlockedMessages().add(args[0].toLowerCase());

        target.sendMessage(TextFormat.GREEN + "You have unlocked the tag " + args[0] + " by " + commandActor.getName());
        commandActor.sendMessage(TextFormat.GREEN + "You have unlocked the tag " + args[0] + " for " + target.getName());

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));
    }

    @Override
    protected @Nullable Player getTarget(@NonNull CommandActor commandActor, @Nullable String s) {
        if (s == null) return null;

        return Server.getInstance().getPlayer(s);
    }
}