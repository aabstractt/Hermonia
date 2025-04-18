package it.bitrule.hermonia.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.registry.ProfileRegistry;
import lombok.NonNull;

public final class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        String xuid = ev.getPlayer().getLoginChainData().getXUID();

        ProfileRegistry.getInstance().unloadProfile(xuid);
        Hermonia.getInstance().setOriginalSkin(xuid, null);
    }
}