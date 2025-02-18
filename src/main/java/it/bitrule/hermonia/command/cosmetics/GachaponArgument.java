package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import lombok.NonNull;

public final class GachaponArgument extends Argument {

    public GachaponArgument() {
        super(
                "gachapon",
                new String[]{},
                ArgumentSpec.of(
                        "/cosmetics gachapon <player>",
                        Predicates.is(1),
                        ArgumentSpec.target("player", false)
                ),
                new PermissionSpec("hermonia.command.cosmetics.gachapon", "You do not have permissions to use this")
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        if (commandActor.toPlayer().isPresent()) {
            commandActor.sendMessage(TextFormat.RED + "You cannot use this in-game");

            return;
        }

        Player target = Server.getInstance().getPlayer(args[0]);
        if (target == null) {
            commandActor.sendMessage("The player " + args[0] + " is not online");

            return;
        }

        target.showFormWindow(FormAPI.simpleWindowForm("main-gachapon", "Gachapon", "Choose a category")
                .addButton("common_shot", TextFormat.colorize("&l&sCommon Shot\n&r&g 500 coins"))
                .addButton("uncommon_shot", TextFormat.colorize("&l&5Uncommon Shot\n&r&g 1000 coins"))
                .addButton("rare_shot", TextFormat.colorize("&l&6Rare Shot\n&r&g 2000 coins"))
                .addButton("lucky_shot", TextFormat.colorize("&l&2Lucky Shot\n&r&g 800 coins"))
                .addButton("extreme_shot", TextFormat.colorize("&l&4Extreme Shot\n&r&g 1500 coins"))
        );
    }
}