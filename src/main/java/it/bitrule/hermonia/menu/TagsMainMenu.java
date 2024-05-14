package it.bitrule.hermonia.menu;

import cn.nukkit.inventory.InventoryType;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.button.RemoveTagButton;
import it.bitrule.hermonia.menu.button.TagCategoryButton;
import it.bitrule.hermonia.model.TagModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class TagsMainMenu extends InventoryMenu {

    public TagsMainMenu() {
        super(InventoryType.CHEST, TextFormat.BLUE + "Tags");
    }

    public void adjustIntern() {
        this.addButton(new RemoveTagButton(0));

        List<String> categories = TagRegistry.getInstance().getTags()
                .stream()
                .map(TagModel::getCategory)
                .distinct()
                .toList();

        AtomicInteger slotCounter = new AtomicInteger(11);

        for (String category : categories) {
            this.addButton(new TagCategoryButton(slotCounter.getAndIncrement(), category));
        }
    }
}