package it.bitrule.hermonia.command.killmessage;

import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.DeathMessageSelectorMenu;
import it.bitrule.plorex.commands.abstraction.DefaultHandler;
import it.bitrule.plorex.commands.actor.CommandActor;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class KillMessageDefaultArgument implements DefaultHandler {

    private @Nullable DeathMessageSelectorMenu tagsMainMenu;

    public void adjustIntern() {
        this.tagsMainMenu = new DeathMessageSelectorMenu();
        this.tagsMainMenu.adjustIntern();
    }

    @Override
    public void submit(@NonNull CommandActor commandActor, @Nullable String s) {
        if (s != null) {
            commandActor.sendMessage(TextFormat.RED + "Use: /tags help");

            return;
        }

        if (this.tagsMainMenu == null) {
            commandActor.sendMessage(TextFormat.RED + "The menu is not ready yet");

            return;
        }

        commandActor.toPlayer()
                .ifPresent(player -> this.tagsMainMenu.open(player, 0));
    }

    public static @NonNull KillMessageDefaultArgument create() {
        KillMessageDefaultArgument killMessageDefaultArgument = new KillMessageDefaultArgument();
        killMessageDefaultArgument.adjustIntern();

        return killMessageDefaultArgument;
    }
}