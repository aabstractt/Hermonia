package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import com.denzelcode.form.event.SimpleFormButtonClickEvent;
import com.denzelcode.form.window.SimpleWindowForm;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.command.cosmetics.CosmeticDefaultArgumentHandler;
import it.bitrule.hermonia.model.CategoryModel;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public final class SimpleFormButtonClickListener implements Listener {

    @EventHandler
    public void onSimpleFormButtonClickEvent(SimpleFormButtonClickEvent ev) {
        Player source = ev.getPlayer();
        if (source == null || !source.isOnline() || ev.isClosed()) return;

        String formName = ev.getForm().getName();
        String buttonName = ev.getButton().getName();

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            source.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        if (formName.equalsIgnoreCase("main-gachapon")) {
            int cost = switch (buttonName) {
                case "common_shot" -> 500;
                case "uncommon_shot" -> 1000;
                case "rare_shot" -> 2000;
                case "lucky_shot" -> 800;
                case "extreme_shot" -> 1500;
                default -> 0;
            };

            if (profileModel.getCoins() < cost) {
                source.sendMessage(TextFormat.RED + "You don't have enough coins to use the gachapon");

                return;
            }

            if (Math.random() <= 0.10) {
                int divided = cost / 4;
                profileModel.setCoins(profileModel.getCoins() - divided); // Remove 25% of the cost
                source.sendMessage(TextFormat.colorize("&4&lBad luck! &r&eYou have unlocked a cosmetics that you already have! You have been refunded 75% of the cost &7(" + divided * 3 + " coins)"));

                Hermonia.getInstance().animateBossbar(source, "&4&lBad luck! &r&eNo new cosmetics unlocked!");
            } else if (buttonName.equals("lucky_shot") || buttonName.equals("extreme_shot")) {
                unlockPercentage(source, profileModel, cost);
            } else {
                List<CosmeticModel> lockedCosmetics = CosmeticRegistry.getInstance().getCosmetics().values().stream()
                        .filter(cosmeticModel -> !profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase()))
                        .toList();
                if (lockedCosmetics.isEmpty()) {
                    source.sendMessage(TextFormat.DARK_RED + "There are no locked cosmetics to unlock");

                    return;
                }

                CosmeticModel cosmeticModel = lockedCosmetics.get(ThreadLocalRandom.current().nextInt(lockedCosmetics.size()));
                profileModel.setCoins(profileModel.getCoins() - cost);

                profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

                source.sendMessage(TextFormat.GREEN + "You have obtained the cosmetic " + TextFormat.AQUA + cosmeticModel.getName());

                Hermonia.getInstance().animateBossbar(source, "&eYou have &6&lUNLOCKED&r&e the cosmetic &u" + cosmeticModel.getName());

                Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));
            }

            return;
        }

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

        if (formName.equals("profile-form")) {
            if (buttonName.equalsIgnoreCase("equip")) {
                showCategories(source, false);
            } else if (buttonName.equalsIgnoreCase("profile-back")) {
                Server.getInstance().dispatchCommand(source, "cosmetics");
            } else if (buttonName.equalsIgnoreCase("unequip")) {
                profileModel.setCosmeticSelected(null);

                source.sendMessage(TextFormat.GREEN + "You have unequipped the cosmetic");

                Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

                Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(source.getLoginChainData().getXUID());
                if (originalSkin == null) {
                    throw new IllegalStateException("The original skin is null");
                }

                source.setSkin(originalSkin);
            }

            return;
        }

        if (formName.endsWith("-categories")) {
            if (buttonName.equalsIgnoreCase("main-form")) {
                Server.getInstance().dispatchCommand(source, "cosmetics");
            } else if (buttonName.equalsIgnoreCase("categories-back")) {
                showProfileForm(source);
            } else {
                CosmeticDefaultArgumentHandler.showCosmetics(source, buttonName, formName.startsWith("locked-"));
            }

            return;
        }

        if (!formName.endsWith("-cosmetics")) return;

        if (buttonName.equalsIgnoreCase("cosmetics-back")) {
            showCategories(source, formName.startsWith("locked-"));

            return;
        }

        CosmeticModel cosmeticModel = CosmeticRegistry.getInstance().getCosmetic(buttonName);
        if (cosmeticModel == null) {
            source.sendMessage(TextFormat.RED + "The cosmetic does not exist");

            return;
        }

        String lastColor = TextFormat.getLastColors(TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + cosmeticModel.getCategory() + "-button")));
        if (lastColor.isEmpty()) lastColor = TextFormat.DARK_RED.toString();

        if (!profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) {
            if (cosmeticModel.getPrice() > profileModel.getCoins()) {
                source.sendMessage(TextFormat.RED + "You don't have enough coins to unlock this cosmetic");

                return;
            }

            profileModel.setCoins(profileModel.getCoins() - cosmeticModel.getPrice());
            profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

            Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

            source.sendMessage(TextFormat.GREEN + "You have unlocked the cosmetic " + cosmeticModel.getName());

            Hermonia.getInstance().animateBossbar(source, "&eYou have &a&lUNLOCKED&r&e the cosmetic " + lastColor + cosmeticModel.getName());

            return;
        }

        profileModel.setCosmeticSelected(cosmeticModel.getName().toLowerCase());

        source.sendMessage(TextFormat.GREEN + "You have selected the cosmetic " + cosmeticModel.getName());

        ProfileRegistry.getInstance().setSkinCache(source.getLoginChainData().getXUID(), source.getSkin());
        Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(source.getLoginChainData().getXUID());
        if (originalSkin == null) {
            throw new IllegalStateException("The original skin is null");
        }

        Hermonia.getInstance().animateBossbar(source, "&eYou have &a&lSELECTED&r&e the cosmetic " + lastColor + cosmeticModel.getName());

        Promise.runAsync(() -> {
            Miwiklark.getRepository(ProfileModel.class).save(profileModel);

            new UpdatePlayerSkinAsyncTask(source, cosmeticModel.getName(), originalSkin).run();
        });
    }

    private static void unlockPercentage(@NonNull Player source, @NonNull ProfileModel profileModel, int cost) {
        List<CategoryModel> categories = new ArrayList<>(CosmeticRegistry.getInstance().getCategories());

        boolean lucky = cost == 800;
        int totalValues = categories.size();
        int totalWeight = categories.stream()
                .filter(categoryModel -> (lucky ? categoryModel.rareShotWidth() : categoryModel.legendaryShotWidth()) > 0)
                .mapToInt(categoryModel -> lucky ? categoryModel.rareShotWidth() : categoryModel.legendaryShotWidth())
                .sum();
        if (totalWeight == 0) return;

        int randomWeight = ThreadLocalRandom.current().nextInt(totalWeight);
        int randomKey = ThreadLocalRandom.current().nextInt(totalValues);

        CategoryModel reward;
        while (randomWeight > (reward = categories.get(randomKey)).width(lucky)) {
            randomWeight = ThreadLocalRandom.current().nextInt(totalWeight);
            randomKey = ThreadLocalRandom.current().nextInt(totalValues);
        }

        CategoryModel finalReward = reward;

        List<CosmeticModel> cosmetics = CosmeticRegistry.getInstance().getCosmetics().values().stream()
                .filter(cosmeticModel -> cosmeticModel.getCategory().equalsIgnoreCase(finalReward.name()))
                .toList();
        CosmeticModel cosmeticModel = cosmetics.get(ThreadLocalRandom.current().nextInt(cosmetics.size()));
        if (profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) {
            // Remove 30% of the cost
            profileModel.setCoins((int) (profileModel.getCoins() - (cost * 0.70)));

            source.sendMessage(TextFormat.GREEN + "You have obtained the cosmetic " + TextFormat.AQUA + cosmeticModel.getName() + TextFormat.GREEN + " but you already have it unlocked! You have been refunded 70% of the cost");
        } else {
            profileModel.setCoins(profileModel.getCoins() - cost);

            profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

            source.sendMessage(TextFormat.GREEN + "You have obtained the cosmetic " + TextFormat.AQUA + cosmeticModel.getName());
        }

        Hermonia.getInstance().animateBossbar(source, "&eYou have &6&lUNLOCKED&r&e the cosmetic &u" + cosmeticModel.getName());

        Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));
    }

    private void showCategories(@NonNull Player player, boolean locked) {
        SimpleWindowForm simpleWindowForm = FormAPI.simpleWindowForm(
                (locked ? "locked" : "unlocked") + "-categories",
                TextFormat.BLUE + TextFormat.BOLD.toString() + "COSMETICS",
                "Select a category to view the cosmetics"
        );

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("The player has not been registered yet");
        }

        CosmeticRegistry.getInstance()
                .getCategories().stream()
                .filter(categoryModel -> !categoryModel.name().equalsIgnoreCase("weekly"))
                .sorted(Comparator.comparingInt(CategoryModel::priority))
                .forEach(categoryModel -> simpleWindowForm.addButton(
                        categoryModel.name(),
                        TextFormat.colorize("%s\n&8Unlocked: &t&l%s&r &8- Total: &l&t%s&r".formatted(
                                Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + categoryModel.name().toLowerCase() + "-button", "Unknown"),
                                profileModel.getUnlockedCosmetics().stream()
                                        .map(CosmeticRegistry.getInstance()::getCosmetic)
                                        .filter(Objects::nonNull)
                                        .filter(cosmeticModel -> cosmeticModel.getCategory().equalsIgnoreCase(categoryModel.name()))
                                        .count(),
                                CosmeticRegistry.getInstance().getCosmeticsByCategory(categoryModel.name()).size()
                        ))
                ));

        simpleWindowForm.addButton(locked ? "main-form" : "categories-back", TextFormat.colorize("&4&lBack"));

        player.showFormWindow(simpleWindowForm);
    }

    public static void showProfileForm(@NonNull Player player) {
        player.showFormWindow(FormAPI.simpleWindowForm("profile-form", "Profile", getContent(player))
                .addButton("equip", "Equip a cosmetic")
                .addButton("unequip", "Unequip current cosmetic")
        );
    }

    public static @NonNull String getContent(@NonNull Player source) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("The player has not been registered yet");
        }

        Map<String, Integer> cosmeticsUnlocked = new HashMap<>();
        for (CosmeticModel cosmeticModel : CosmeticRegistry.getInstance().getCosmetics().values()) {
            if (!profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) continue;

            cosmeticsUnlocked.put(cosmeticModel.getCategory(), cosmeticsUnlocked.getOrDefault(cosmeticModel.getCategory(), 0) + 1);
        }

        return TextFormat.GRAY + "Your coins: " + TextFormat.GOLD + profileModel.getCoins() + "\n" + TextFormat.GRAY + "Cosmetics Unlocked: " + (cosmeticsUnlocked.isEmpty() ? "None" : "\n" + cosmeticsUnlocked.entrySet().stream()
                .map(entry -> TextFormat.GRAY + " - " + TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + entry.getKey().toLowerCase() + "-button", entry.getKey())) + TextFormat.GRAY + ": " + entry.getValue() + TextFormat.YELLOW + " (" + percentage(CosmeticRegistry.getInstance().getCosmeticsByCategory(entry.getKey()).size(), entry.getValue()) + "%%)")
                .collect(Collectors.joining("\n")));
    }

    private static double percentage(int total, int current) {
        return new BigDecimal((current * 100.0) / total).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}