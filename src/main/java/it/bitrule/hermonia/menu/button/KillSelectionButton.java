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
import it.bitrule.hermonia.components.DeathContext;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

@RequiredArgsConstructor @Data
public final class KillSelectionButton  implements Button, ButtonClickable {

    public static @NonNull String UNLOCKED = "&r%s\n&r\n&eClick to select this message!";
    public static @NonNull String SELECTED = "&r%s\n&r\n&9This message is already selected!";
    public static @NonNull String LOCKED = "&r%s\n&r\n&cYou don't have this message yet.";

    private final int slot;
    private final @NonNull String killMessage;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) return Item.get(ItemID.DYE, DyeColor.RED.getWoolData()).setCustomName(TextFormat.RED + "An error occurred while loading your profile.");
        if (profileModel.getUnlockedMessages() == null) profileModel.setUnlockedMessages(new ArrayList<>());

        int itemMeta = DyeColor.GRAY.getDyeData();
        String customName = "&r&a&l";
        String itemLore;
        if (Objects.equals(profileModel.getMessageSelected(), this.killMessage)) {
            itemMeta = DyeColor.PURPLE.getDyeData();
            itemLore = SELECTED;
            customName = "&r&9&l";
        } else if (this.killMessage.equals("default") || profileModel.getUnlockedMessages().contains(this.killMessage.toLowerCase())) {
            itemMeta = DyeColor.LIME.getDyeData();
            itemLore = UNLOCKED;
        } else {
            itemLore = LOCKED;
            customName = "&r&c&l";
        }

        return new ItemDye(itemMeta)
                .setCustomName(TextFormat.colorize(customName) + this.killMessage)
                .setLore(TextFormat.colorize(itemLore.formatted(ProfileRegistry.getInstance().desiredMessage(
                        this.killMessage,
                        new DeathContext(
                                "",
                                "contact_with",
                                Map.of(
                                        "victim", player.getName(),
                                        "victim_kills", 0,
                                        "killer", "bitrule",
                                        "killer_kills", 0
                                )
                        )
                ))));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return false;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return false;

        if (!this.killMessage.equals("default") && !profileModel.getUnlockedMessages().contains(this.killMessage.toLowerCase())) {
            source.sendMessage(TextFormat.RED + "You don't have this message yet.");

            return true;
        }

        if (Objects.equals(profileModel.getMessageSelected(), this.killMessage.toLowerCase())) {
            source.sendMessage(TextFormat.RED + "This message is already selected.");

            return true;
        }

        profileModel.setMessageSelected(this.killMessage.toLowerCase());
        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

        source.sendMessage(TextFormat.GREEN + "Your tag has been set to " + this.killMessage + ".");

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