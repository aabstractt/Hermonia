package it.bitrule.hermonia.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.hermonia.registry.ProfileRegistry;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        ProfileRegistry.getInstance().unloadProfile(ev.getPlayer().getLoginChainData().getXUID());
    }
}