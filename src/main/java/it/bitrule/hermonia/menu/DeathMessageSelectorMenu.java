package it.bitrule.hermonia.menu;

import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.menu.button.KillSelectionButton;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

import java.util.concurrent.atomic.AtomicInteger;

public final class DeathMessageSelectorMenu extends InventoryMenu {

    public DeathMessageSelectorMenu() {
        super(FakeInventoryType.CHEST, TextFormat.BLUE + "Kill Messages");
    }

    public void adjustIntern() {
        AtomicInteger slotCounter = new AtomicInteger(9);

        for (String killMessage : ProfileRegistry.getInstance().getKillMessages()) {
            this.addButton(new KillSelectionButton(slotCounter.getAndIncrement(), killMessage));
        }
    }
}