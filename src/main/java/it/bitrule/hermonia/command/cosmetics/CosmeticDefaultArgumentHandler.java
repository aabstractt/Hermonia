package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.utils.TextFormat;
import it.bitrule.plorex.commands.abstraction.DefaultHandler;
import it.bitrule.plorex.commands.actor.CommandActor;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class CosmeticDefaultArgumentHandler implements DefaultHandler {

    @Override
    public void submit(@NonNull CommandActor commandActor, @Nullable String s) {
        Player source = commandActor.toPlayer().orElse(null);
        if (source == null) {
            commandActor.sendMessage(TextFormat.RED + "This command can only be executed by a player");

            return;
        }

        GachaponArgument.showProfileForm(source);
    }
}