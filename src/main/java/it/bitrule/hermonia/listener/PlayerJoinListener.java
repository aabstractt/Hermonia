package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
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

        Skin skin = player.getSkin();
        if (skin.getSkinData().data.length == 0) {
            player.kick(TextFormat.RED + "Unable to load your skin, please try to rejoin");

            return;
        }

        Promise.runAsync(() -> {
            ProfileModel profileModel = Miwiklark.getRepository(ProfileModel.class)
                    .findOne(player.getLoginChainData().getXUID())
                    .orElse(new ProfileModel(player.getLoginChainData().getXUID()));

            ProfileRegistry.getInstance().registerNewProfile(profileModel);

            Hermonia.getInstance().setOriginalSkin(player.getLoginChainData().getXUID(), skin);
            Hermonia.getInstance().overwriteSkin(player);
        });
    }
}