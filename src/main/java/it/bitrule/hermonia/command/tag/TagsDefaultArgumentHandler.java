package it.bitrule.hermonia.command.tag;

import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.TagsMainMenu;
import it.bitrule.plorex.commands.abstraction.DefaultHandler;
import it.bitrule.plorex.commands.actor.CommandActor;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class TagsDefaultArgumentHandler implements DefaultHandler {

    private @Nullable TagsMainMenu tagsMainMenu;

    public void adjustIntern() {
        this.tagsMainMenu = new TagsMainMenu();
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

    public static @NonNull TagsDefaultArgumentHandler create() {
        TagsDefaultArgumentHandler tagsDefaultArgumentHandler = new TagsDefaultArgumentHandler();
        tagsDefaultArgumentHandler.adjustIntern();

        return tagsDefaultArgumentHandler;
    }
}