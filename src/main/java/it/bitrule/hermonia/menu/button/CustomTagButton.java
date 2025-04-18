package it.bitrule.hermonia.menu.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemNetherStar;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonDroppable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.Data;
import lombok.NonNull;

@Data
public class CustomTagButton implements ButtonDroppable, Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("ProfileModel not found for player " + player.getName());
        }

        Item item = new ItemNetherStar()
                .setCustomName(TextFormat.colorize("&r&b&lCustom Prefix"));
        if (System.currentTimeMillis() > DateUtils.parseDate(profileModel.getSubscriptionEndDate())) {
            return item.setLore(TextFormat.colorize("&r&7Click to set a custom prefix.\n&r&cYou need a subscription to use this feature."));
        }

        long suffixChangedAt = DateUtils.parseDate(profileModel.getSuffixChangedAt());
        if (Hermonia.CUSTOM_PREFIX_COUNTDOWN > System.currentTimeMillis() - suffixChangedAt) {
            return item.setLore(TextFormat.colorize("&r&4You can change your prefix in\n&d&l" + DateUtils.parseMillis(Hermonia.CUSTOM_PREFIX_COUNTDOWN - (System.currentTimeMillis() - suffixChangedAt)) + "&r\n&d\n&r&a[Q/Drop Key]&7 to hide/show the custom prefix."));
        }

        return item.setLore(TextFormat.colorize("&r&7Click to set a custom prefix."));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return false;

        if (System.currentTimeMillis() > DateUtils.parseDate(profileModel.getSubscriptionEndDate())) {
            source.sendMessage(TextFormat.RED + "You need a subscription to use this feature.");
        } else if (Hermonia.CUSTOM_PREFIX_COUNTDOWN > System.currentTimeMillis() - DateUtils.parseDate(profileModel.getSuffixChangedAt())) {
            source.sendMessage(TextFormat.RED + "You already have a custom prefix active.");
        } else {
            InputWrapper.listenInput(
                    source,
                    TextFormat.colorize("&2&lPREFIXES\n&r&7Type the prefix you want to set."),
                   wrapper -> {
                        String textRaw = wrapper.getTextRaw().trim();
                        if (textRaw.isBlank()) {
                            source.sendMessage(TextFormat.RED + "The prefix can't be empty.");

                            return false;
                        }

                        if (textRaw.length() > 16) {
                            source.sendMessage(TextFormat.RED + "The prefix can't be longer than 16 characters.");

                            return false;
                        }

                        profileModel.setSuffixTagSelected(wrapper.getText().trim());
                        profileModel.setSuffixChangedAt(DateUtils.parseLong(System.currentTimeMillis()));

                        source.sendMessage(TextFormat.GREEN + "The prefix has been set to " + TextFormat.colorize(wrapper.getText().trim()));

                        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

                        return true;
                   }
            );
        }

        return true;
    }

    @Override
    public boolean onDrop(@NonNull MenuViewer menuViewer) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return false;

        profileModel.setShowingSuffix(!profileModel.isShowingSuffix());
        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        source.sendMessage(TextFormat.GREEN + "The suffix is now " + (profileModel.isShowingSuffix() ? "visible" : "hidden"));

        return true;
    }
}
