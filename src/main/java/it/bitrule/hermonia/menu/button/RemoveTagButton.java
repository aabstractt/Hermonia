package it.bitrule.hermonia.menu.button;

import cn.nukkit.Player;
import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.hermonia.menu.TagsSelectorMenu;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class RemoveTagButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return Block.get(BlockID.REDSTONE_TORCH).toItem()
                .setCustomName(TextFormat.RESET.toString() + TextFormat.RED + "Remove current tag")
                .setLore(TextFormat.RESET.toString() + TextFormat.GRAY + "Click to remove the current tag.");
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return false;

        if (profileModel.getTagSelected() == null) {
            source.sendMessage(TextFormat.RED + "You don't have a tag selected.");

            return true;
        }

        profileModel.setTagSelected(null);

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        source.sendMessage(TextFormat.GREEN + "Your tag has been removed.");

        SessionMenu sessionMenu = menuViewer.getCurrentSessionMenu();
        if (sessionMenu == null) return true;

        InventoryMenu inventoryMenu = sessionMenu.getInventoryMenu();
        if (inventoryMenu instanceof TagsSelectorMenu) {
            ((TagsSelectorMenu) inventoryMenu).adjustIntern();
        }

        return true;
    }
}