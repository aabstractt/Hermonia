package it.bitrule.hermonia.command.tag;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.TagRegistry;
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

public final class TagUnlockArgument extends ArgumentWithTarget<Player> {

    public TagUnlockArgument() {
        super(
                "unlock",
                new String[0],
                ArgumentSpec.of(
                        "/<label> unlock <player> <tag>",
                        Predicates.is(2),
                        ArgumentSpec.target("player"),
                        ArgumentSpec.string(
                                "tag",
                                TagRegistry.getInstance()
                                        .getTags().values()
                                        .stream()
                                        .map(TagModel::getName)
                                        .toArray(String[]::new)
                        )
                ),
                new PermissionSpec("hermonia.tag.unlock", TextFormat.RED + "You don't have the permission to unlock a tag")
        );
    }

    @Override
    protected void execute(@NonNull CommandActor commandActor, @Nullable Player target, @NonNull String s, @NonNull String[] args) {
        if (target == null) {
            commandActor.sendMessage(TextFormat.RED + "The player is not online");

            return;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getUnsafeProfile(target.getLoginChainData().getXUID());
        if (profileModel == null) {
            commandActor.sendMessage(TextFormat.RED + "The player has not been registered yet");

            return;
        }

        TagModel tagModel = TagRegistry.getInstance().getUnsafeTag(args[1]);
        if (tagModel == null) {
            commandActor.sendMessage(TextFormat.RED + "The tag does not exist");

            return;
        }

        if (profileModel.getUnlockedTags().contains(tagModel.getName().toLowerCase())) {
            commandActor.sendMessage(TextFormat.RED + "The player has already unlocked this tag");

            return;
        }

        profileModel.getUnlockedTags().add(tagModel.getName().toLowerCase());

        target.sendMessage(TextFormat.GREEN + "You have unlocked the tag " + tagModel.getName() + " by " + commandActor.getName());
        commandActor.sendMessage(TextFormat.GREEN + "You have unlocked the tag " + tagModel.getName() + " for " + target.getName());

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));
    }

    @Override
    protected @Nullable Player getTarget(@NonNull CommandActor commandActor, @Nullable String s) {
        if (s == null) return null;

        return Server.getInstance().getPlayer(s);
    }
}