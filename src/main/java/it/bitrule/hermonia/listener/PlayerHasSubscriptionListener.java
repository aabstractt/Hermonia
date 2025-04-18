package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.stray.common.utils.date.DateUtils;
import it.bitrule.stray.server.event.PlayerHasSubscriptionEvent;
import lombok.NonNull;

public class PlayerHasSubscriptionListener implements Listener {

    @EventHandler
    public void onPlayerHasSubscriptionEvent(@NonNull PlayerHasSubscriptionEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) {
            throw new IllegalStateException("Player " + source.getName() + " is not online");
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("ProfileModel not found for player " + source.getName());
        }

        ev.setSubscription(DateUtils.parseDate(profileModel.getSubscriptionEndDate()) > System.currentTimeMillis());
    }
}