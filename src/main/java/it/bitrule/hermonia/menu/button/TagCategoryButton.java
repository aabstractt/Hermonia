package it.bitrule.hermonia.menu.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemNameTag;
import cn.nukkit.utils.TextFormat;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.hermonia.menu.TagsSelectorMenu;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class TagCategoryButton implements Button, ButtonClickable {

    private final int slot;
    private final @NonNull String category;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemNameTag().setCustomName(TextFormat.RESET.toString() + TextFormat.ESCAPE + "u" + TextFormat.BOLD + this.category);
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        SessionMenu sessionMenu = menuViewer.getCurrentSessionMenu();
        if (sessionMenu == null) return false;

        TagsSelectorMenu tagsSelectorMenu = new TagsSelectorMenu(this.category, sessionMenu.getInventoryMenu());
        tagsSelectorMenu.adjustIntern();
        tagsSelectorMenu.open(source, 1);

        return true;
    }
}