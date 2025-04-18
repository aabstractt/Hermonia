package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.JavaUtils;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

public final class AddCoinsArgument extends Argument {

    public AddCoinsArgument() {
        super(
                "addcoins",
                new String[]{"addc"},
                ArgumentSpec.of(
                        "/cosmetics addcoins <player> <amount>",
                        Predicates.is(2),
                        ArgumentSpec.target("player", false),
                        ArgumentSpec.integer("amount")
                ),
                new PermissionSpec("hermonia.command.cosmetics.addcoins", "You do not have permission to add coins to a player")
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        Player target = Server.getInstance().getPlayer(args[0]);
        if (target == null) {
            commandActor.sendMessage("The player " + args[0] + " is not online");

            return;
        }

        Integer amount = JavaUtils.parseNumeric(args[1]);
        if (amount == null) {
            commandActor.sendMessage("The amount must be a number");

            return;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(target.getLoginChainData().getXUID());
        if (profileModel == null) {
            commandActor.sendMessage("The player " + args[0] + " has not been registered yet");

            return;
        }

        profileModel.setCoins(profileModel.getCoins() + amount);

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        commandActor.sendMessage(TextFormat.GREEN + "You have added " + TextFormat.AQUA + amount + TextFormat.GREEN + " coins to the player " + TextFormat.AQUA + args[0]);

        target.sendMessage(TextFormat.colorize("&eYou just earned &u" + amount + " &ecoins!"));

        Hermonia.getInstance().animateBossbar(target, "&eYou just earned &u" + amount + "&e coins! &7(&a" + profileModel.getCoins() + " Total&7)");
    }
}