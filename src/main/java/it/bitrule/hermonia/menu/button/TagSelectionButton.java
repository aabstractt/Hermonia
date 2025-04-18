package it.bitrule.hermonia.menu.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemDye;
import cn.nukkit.item.ItemID;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.components.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor @Data
public final class TagSelectionButton implements Button, ButtonClickable {

    public static @NonNull String TAG_UNLOCKED = "&r%s %s\n&r\n&eClick to select this tag!";
    public static @NonNull String TAG_SELECTED = "&r%s %s\n&r\n&9This tag is already selected!";
    public static @NonNull String TAG_LOCKED = "&r%s %s\n&r\n&cYou don't have this tag yet.";

    private final int slot;
    private final @NonNull TagModel tagModel;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) return Item.get(ItemID.DYE, DyeColor.RED.getWoolData()).setCustomName(TextFormat.RED + "An error occurred while loading your profile.");

        int itemMeta = DyeColor.GRAY.getDyeData();
        String customName = "&r&a&l";
        String itemLore;
        if (profileModel.getTagSelected() != null && profileModel.getTagSelected().equalsIgnoreCase(tagModel.getName())) {
            itemMeta = DyeColor.PURPLE.getDyeData();
            itemLore = TAG_SELECTED;
            customName = "&r&9&l";
        } else if (profileModel.getUnlockedTags().contains(tagModel.getName().toLowerCase())) {
            itemMeta = DyeColor.LIME.getDyeData();
            itemLore = TAG_UNLOCKED;
        } else {
            itemLore = TAG_LOCKED;
            customName = "&r&c&l";
        }

        return new ItemDye(itemMeta)
                .setCustomName(TextFormat.colorize(customName) + tagModel.getName())
                .setLore(TextFormat.colorize(itemLore.formatted(tagModel.getFormat(), player.getName())));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return false;

        if (!profileModel.getUnlockedTags().contains(tagModel.getName().toLowerCase())) {
            source.sendMessage(TextFormat.RED + "You don't have this tag yet.");

            return true;
        }

        if (Objects.equals(profileModel.getTagSelected(), tagModel.getName().toLowerCase())) {
            source.sendMessage(TextFormat.RED + "This tag is already selected.");

            return true;
        }

        profileModel.setTagSelected(tagModel.getName().toLowerCase());
        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        source.sendMessage(TextFormat.GREEN + "Your tag has been set to " + tagModel.getName() + ".");

        Server.getInstance().getScheduler().scheduleDelayedTask(
                Hermonia.getInstance(),
                () -> Button.setLiteralItem(
                        menuViewer.getInventory(),
                        this.slot,
                        this.toNukkitItem(source)
                ),
                5
        );

        return true;
    }
}