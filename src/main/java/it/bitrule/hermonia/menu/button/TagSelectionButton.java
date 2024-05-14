package it.bitrule.hermonia.menu.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemID;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class TagSelectionButton implements Button, ButtonClickable {

    public static @NonNull String TAG_UNLOCKED = "&r%s %s\n&r\n&eClick to select this tag!";
    public static @NonNull String TAG_SELECTED = "&r%s %s\n&r\n&aAlready selected!";
    public static @NonNull String TAG_LOCKED = "&r%s %s\n&r\n&cYou don't have this tag yet.";

    private final int slot;
    private final @NonNull TagModel tagModel;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getUnsafeProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) return Item.get(ItemID.DYE, DyeColor.RED.getWoolData()).setCustomName(TextFormat.RED + "An error occurred while loading your profile.");

        int itemMeta = DyeColor.GRAY.getWoolData();
        String customName = "&r&a&l";
        String itemLore;
        if (profileModel.getTagSelected() != null && profileModel.getTagSelected().equals(tagModel.getName())) {
            itemMeta = DyeColor.LIME.getWoolData();
            itemLore = TAG_SELECTED;
        } else if (profileModel.getUnlockedTags().contains(tagModel.getName().toLowerCase())) {
            itemMeta = DyeColor.LIGHT_BLUE.getWoolData();
            itemLore = TAG_UNLOCKED;
        } else {
            itemLore = TAG_LOCKED;
            customName = "&r&c&l";
        }

        return Item.get(ItemID.DYE, itemMeta)
                .setCustomName(TextFormat.colorize(customName))
                .setLore(TextFormat.colorize(itemLore.formatted(tagModel.getFormat(), tagModel.getName())));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}