package it.bitrule.hermonia.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.button.RemoveTagButton;
import it.bitrule.hermonia.menu.button.TagSelectionButton;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import lombok.NonNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class TagsSelectorMenu extends InventoryMenu {

    public TagsSelectorMenu() {
        super(InventoryType.CHEST, TextFormat.BLUE + "Tags");
    }

    public void adjustIntern(@NonNull String category) {
        this.addButton(new BackButton(
                0,
                Item.get(Item.ARROW),
                player -> {}
        ));
        this.addButton(new RemoveTagButton(3));
        this.addButton(new RemoveTagButton(5));

        AtomicInteger slotCounter = new AtomicInteger(9);

        List<TagModel> tags = TagRegistry.getInstance().getTags()
                .stream()
                .filter(tagModel -> tagModel.getCategory().equals(category))
                .toList();
        for (TagModel tag : tags) {
            this.addButton(new TagSelectionButton(slotCounter.getAndIncrement(), tag));
        }
    }
}