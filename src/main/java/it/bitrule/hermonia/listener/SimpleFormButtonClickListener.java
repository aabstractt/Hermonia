package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.event.SimpleFormButtonClickEvent;
import it.bitrule.hermonia.command.cosmetics.CosmeticDefaultArgumentHandler;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;

public final class SimpleFormButtonClickListener implements Listener {

    @EventHandler
    public void onSimpleFormButtonClickEvent(SimpleFormButtonClickEvent ev) {
        Player source = ev.getPlayer();
        if (source == null || !source.isOnline()) return;

        String formName = ev.getForm().getName();
        if (formName.equalsIgnoreCase("categories")) {
            CosmeticDefaultArgumentHandler.showCosmetics(source, ev.getButton().getName());

            return;
        }

        if (!formName.endsWith("-cosmetics")) return;

        CosmeticModel cosmeticModel = CosmeticRegistry.getInstance().getCosmetic(ev.getButton().getName());
        if (cosmeticModel == null) {
            source.sendMessage(TextFormat.RED + "The cosmetic does not exist");

            return;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            source.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        if (!source.isOp() && !profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) {
            if (cosmeticModel.getPrice() > profileModel.getCoins()) {
                source.sendMessage(TextFormat.RED + "You don't have enough coins to unlock this cosmetic");

                return;
            }

            profileModel.setCoins(profileModel.getCoins() - cosmeticModel.getPrice());
            profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

            Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

            source.sendMessage(TextFormat.GREEN + "You have unlocked the cosmetic " + cosmeticModel.getName());

            return;
        }

        profileModel.setCosmeticSelected(cosmeticModel.getName().toLowerCase());

        source.sendMessage(TextFormat.GREEN + "You have selected the cosmetic " + cosmeticModel.getName());

        ProfileRegistry.getInstance().setSkinCache(source.getLoginChainData().getXUID(), source.getSkin());

        Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(source.getLoginChainData().getXUID());
        Promise.runAsync(() -> {
            Miwiklark.getRepository(ProfileModel.class).save(profileModel);

            new UpdatePlayerSkinAsyncTask(source, cosmeticModel.getName(), originalSkin).run();
        });
    }
}