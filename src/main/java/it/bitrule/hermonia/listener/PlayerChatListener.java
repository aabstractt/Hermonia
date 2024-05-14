package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerChatEvent;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.registry.TagRegistry;
import lombok.NonNull;

public final class PlayerChatListener implements Listener {

    @EventHandler
    public void onPlayerChatEvent(@NonNull PlayerChatEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        ProfileModel profileModel = ProfileRegistry.getInstance().getUnsafeProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return;

        String tagSelected = profileModel.getTagSelected();
        if (tagSelected == null) return;

        TagModel tagModel = TagRegistry.getInstance().getUnsafeTag(tagSelected);
        if (tagModel == null) return;

        ev.setFormat(tagModel.getFormat() + " " + ev.getFormat());
    }
}