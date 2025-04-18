package it.bitrule.hermonia.menu;

import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.button.CustomTagButton;
import it.bitrule.hermonia.menu.button.RemoveTagButton;
import it.bitrule.hermonia.menu.button.TagCategoryButton;
import it.bitrule.hermonia.components.model.TagModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class TagsMainMenu extends InventoryMenu {

    public TagsMainMenu() {
        super(FakeInventoryType.CHEST, TextFormat.BLUE + "Tags");
    }

    public void adjustIntern() {
        this.addButton(new RemoveTagButton(0));
        this.addButton(new CustomTagButton(8));

        List<String> categories = TagRegistry.getInstance().getTags()
                .stream()
                .map(TagModel::getCategory)
                .distinct()
                .toList();

        AtomicInteger slotCounter = new AtomicInteger(9);

        for (String category : categories) {
            this.addButton(new TagCategoryButton(slotCounter.getAndIncrement(), category));
        }
    }
}