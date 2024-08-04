package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import com.denzelcode.form.event.SimpleFormButtonClickEvent;
import com.denzelcode.form.window.SimpleWindowForm;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.command.cosmetics.CosmeticDefaultArgumentHandler;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class SimpleFormButtonClickListener implements Listener {

    @EventHandler
    public void onSimpleFormButtonClickEvent(SimpleFormButtonClickEvent ev) {
        Player source = ev.getPlayer();
        if (source == null || !source.isOnline() || ev.isClosed()) return;

        String formName = ev.getForm().getName();
        String buttonName = ev.getButton().getName();

        if (formName.endsWith("main-form")) {
            if (buttonName.equalsIgnoreCase("profile")) {
                showProfileForm(source);

                return;
            }

            if (buttonName.equalsIgnoreCase("categories")) {
                showCategories(source, true);

                return;
            }
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            source.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        if (formName.equals("profile-form")) {
            if (buttonName.equalsIgnoreCase("equip")) {
                showCategories(source, false);

                return;
            }

            if (buttonName.equalsIgnoreCase("unequip")) {
                profileModel.setCosmeticSelected(null);

                source.sendMessage(TextFormat.GREEN + "You have unequipped the cosmetic");

                Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

                Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(source.getLoginChainData().getXUID());
                if (originalSkin == null) {
                    throw new IllegalStateException("The original skin is null");
                }

                source.setSkin(originalSkin);

                return;
            }
        }

        if (formName.endsWith("-categories")) {
            CosmeticDefaultArgumentHandler.showCosmetics(source, buttonName, formName.startsWith("locked-"));

            return;
        }

        if (!formName.endsWith("-cosmetics")) return;

        CosmeticModel cosmeticModel = CosmeticRegistry.getInstance().getCosmetic(buttonName);
        if (cosmeticModel == null) {
            source.sendMessage(TextFormat.RED + "The cosmetic does not exist");

            return;
        }

        if (!source.isOp() && !profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) {
            if (cosmeticModel.getPrice() > profileModel.getCoins()) {
                source.sendMessage(TextFormat.RED + "You don't have enough coins to unlock this cosmetic");

                return;
            }

            profileModel.setCoins(profileModel.getCoins() - cosmeticModel.getPrice());
            profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

            Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

            source.sendMessage(TextFormat.GREEN + "You have unlocked the cosmetic " + cosmeticModel.getName());

            return;
        }

        profileModel.setCosmeticSelected(cosmeticModel.getName().toLowerCase());

        source.sendMessage(TextFormat.GREEN + "You have selected the cosmetic " + cosmeticModel.getName());

        ProfileRegistry.getInstance().setSkinCache(source.getLoginChainData().getXUID(), source.getSkin());
        Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(source.getLoginChainData().getXUID());
        if (originalSkin == null) {
            throw new IllegalStateException("The original skin is null");
        }

        Promise.runAsync(() -> {
            Miwiklark.getRepository(ProfileModel.class).save(profileModel);

            new UpdatePlayerSkinAsyncTask(source, cosmeticModel.getName(), originalSkin).run();
        });
    }

    private void showCategories(@NonNull Player player, boolean locked) {
        SimpleWindowForm simpleWindowForm = FormAPI.simpleWindowForm(
                (locked ? "locked" : "unlocked") + "-categories",
                TextFormat.BLUE + TextFormat.BOLD.toString() + "COSMETICS",
                "Select a category to view the cosmetics"
        );

        CosmeticRegistry.getInstance()
                .getCategories()
                .forEach(categoryName -> simpleWindowForm.addButton(categoryName, TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + categoryName + "-button"))));

        player.showFormWindow(simpleWindowForm, 18212);
    }

    private void showProfileForm(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            player.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        Map<String, Integer> cosmeticsUnlocked = new HashMap<>();
        for (String cosmeticName : profileModel.getUnlockedCosmetics()) {
            CosmeticModel cosmeticModel = CosmeticRegistry.getInstance().getCosmetic(cosmeticName);
            if (cosmeticModel == null) continue;

            cosmeticsUnlocked.put(cosmeticModel.getCategory(), cosmeticsUnlocked.getOrDefault(cosmeticModel.getCategory(), 0) + 1);
        }

        SimpleWindowForm simpleWindowForm = FormAPI.simpleWindowForm(
                "profile-form",
                "Profile",
                "Your coins: " + profileModel.getCoins() + "\nCosmetics Unlocked: " + (cosmeticsUnlocked.isEmpty() ? "None" : "\n" + cosmeticsUnlocked.entrySet().stream()
                        .map(entry -> " - " + TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + entry.getKey() + "-button")) + TextFormat.GRAY + ": " + entry.getValue())
                        .collect(Collectors.joining("\n")))
        );

        player.showFormWindow(simpleWindowForm.addButton("equip", "Equip a cosmetic")
                .addButton("unequip", "Unequip current cosmetic"));
    }
}