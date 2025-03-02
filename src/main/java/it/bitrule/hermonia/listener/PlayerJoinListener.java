package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import java.awt.*;
import java.util.Optional;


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

        System.out.println("Player " + player.getName() + " joined with skin length " + skin.getSkinData().data.length);

        Promise.runAsync(() -> {
            ProfileModel profileModel = Miwiklark.getRepository(ProfileModel.class)
                    .findOne(player.getLoginChainData().getXUID())
                    .orElse(new ProfileModel(player.getLoginChainData().getXUID()));

            ProfileRegistry.getInstance().registerNewProfile(profileModel);

            ProfileRegistry.getInstance().setSkinCache(player.getLoginChainData().getXUID(), skin);

            Optional.ofNullable(profileModel.getCosmeticSelected())
                    .map(CosmeticRegistry.getInstance()::getCosmetic)
                    .ifPresent(cosmeticModel -> new UpdatePlayerSkinAsyncTask(player, cosmeticModel.getName(), skin).run());
        });
    }
}