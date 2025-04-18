package it.bitrule.hermonia.menu;

import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.button.RemoveTagButton;
import it.bitrule.hermonia.menu.button.TagSelectionButton;
import it.bitrule.hermonia.components.model.TagModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import lombok.NonNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class TagsSelectorMenu extends InventoryMenu {

    private final @NonNull String category;
    private final @NonNull InventoryMenu oldMenu;

    public TagsSelectorMenu(@NonNull String category, @NonNull InventoryMenu oldMenu) {
        super(FakeInventoryType.CHEST, TextFormat.BLUE + "Tags");

        this.category = category;
        this.oldMenu = oldMenu;
    }

    public void adjustIntern() {
        this.addButton(new BackButton(
                0,
                Item.get(Item.ARROW),
                player -> this.oldMenu.open(player, 1)
        ));
        this.addButton(new RemoveTagButton(3));
        this.addButton(new RemoveTagButton(5));

        AtomicInteger slotCounter = new AtomicInteger(9);

        List<TagModel> tags = TagRegistry.getInstance().getTags()
                .stream()
                .filter(tagModel -> tagModel.getCategory().equals(this.category))
                .toList();
        for (TagModel tag : tags) {
            this.addButton(new TagSelectionButton(slotCounter.getAndIncrement(), tag));
        }
    }
}