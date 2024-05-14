package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerChatEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.registry.TagRegistry;
import lombok.NonNull;

import java.util.Optional;

public final class PlayerChatListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onPlayerChatEvent(@NonNull PlayerChatEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        ProfileModel profileModel = ProfileRegistry.getInstance().getUnsafeProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return;

        TagModel tagModel = Optional.ofNullable(profileModel.getTagSelected())
                .map(TagRegistry.getInstance()::getUnsafeTag)
                .orElse(null);

        String currentFormat = ev.getFormat();
        ev.setFormat(
                currentFormat.replace(
                        "<first_tag>",
                        tagModel == null || tagModel.isSuffixOrdered() ? "" : TextFormat.colorize(tagModel.getFormat()) + " "
                ).replace(
                        "<second_tag>",
                        tagModel == null || !tagModel.isSuffixOrdered() ? "" : " " + TextFormat.colorize(tagModel.getFormat()) + " "
                )
        );
    }
}