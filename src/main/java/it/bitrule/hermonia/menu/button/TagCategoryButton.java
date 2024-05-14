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
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class TagCategoryButton implements Button, ButtonClickable {

    private final int slot;
    private final @NonNull String category;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemNameTag().setCustomName(TextFormat.ESCAPE + "u" + TextFormat.BOLD + this.category);
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        TagsSelectorMenu tagsSelectorMenu = new TagsSelectorMenu();
        tagsSelectorMenu.adjustIntern(this.category);
        tagsSelectorMenu.open(source, 1);

        return true;
    }
}