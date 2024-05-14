package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

public final class PlayerJoinListener implements Listener {

    /**
     * Handle the player join event
     * @param ev the event
     */
    @EventHandler
    public void onPlayerJoinEvent(@NonNull PlayerJoinEvent ev) {
        Player player = ev.getPlayer();
        if (player == null) {
            throw new IllegalStateException("The player is null");
        }

        Promise.runAsync(() -> ProfileRegistry.getInstance()
                .registerNewProfile(Miwiklark.getRepository(ProfileModel.class)
                        .findOne(player.getLoginChainData().getXUID())
                        .orElse(new ProfileModel(player.getLoginChainData().getXUID()))
                )
        );
    }
}