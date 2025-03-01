package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.form.window.SimpleForm;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.model.CategoryModel;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class GachaponArgument extends Argument {

    public GachaponArgument() {
        super(
                "gachapon",
                new String[]{},
                ArgumentSpec.of(
                        "/cosmetics gachapon <player>",
                        Predicates.is(1),
                        ArgumentSpec.target("player", false)
                ),
                new PermissionSpec("hermonia.command.cosmetics.gachapon", "You do not have permissions to use this")
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        if (commandActor.toPlayer().isPresent()) {
            commandActor.sendMessage(TextFormat.RED + "You cannot use this in-game");

            return;
        }

        Player target = Server.getInstance().getPlayer(args[0]);
        if (target == null) {
            commandActor.sendMessage("The player " + args[0] + " is not online");

            return;
        }

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(target.getLoginChainData().getXUID());
        if (profileModel == null) {
            commandActor.sendMessage("The player " + args[0] + " does not have a profile");

            return;
        }

        Consumer<String> submit = categoryName -> {
            int cost = switch (categoryName) {
                case "common_shot" -> 500;
                case "uncommon_shot" -> 1000;
                case "rare_shot" -> 2000;
                case "lucky_shot" -> 800;
                case "extreme_shot" -> 1500;
                default -> 0;
            };

            if (profileModel.getCoins() < cost) {
                target.sendMessage(TextFormat.RED + "You don't have enough coins to use the gachapon");

                return;
            }

            if (Math.random() <= 0.10) {
                int divided = cost / 4;
                profileModel.setCoins(profileModel.getCoins() - divided); // Remove 25% of the cost
                target.sendMessage(TextFormat.colorize("&4&lBad luck! &r&eYou have unlocked a cosmetics that you already have! You have been refunded 75% of the cost &7(" + divided * 3 + " coins)"));

                Hermonia.getInstance().animateBossbar(target, "&4&lBad luck! &r&eNo new cosmetics unlocked!");
            } else if (categoryName.equals("lucky_shot") || categoryName.equals("extreme_shot")) {
                unlockPercentage(target, profileModel, cost);
            } else {
                List<CosmeticModel> lockedCosmetics = CosmeticRegistry.getInstance().getCosmetics().values().stream()
                        .filter(cosmeticModel -> !profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase()))
                        .toList();
                if (lockedCosmetics.isEmpty()) {
                    target.sendMessage(TextFormat.DARK_RED + "There are no locked cosmetics to unlock");

                    return;
                }

                CosmeticModel cosmeticModel = lockedCosmetics.get(ThreadLocalRandom.current().nextInt(lockedCosmetics.size()));
                profileModel.setCoins(profileModel.getCoins() - cost);

                profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

                target.sendMessage(TextFormat.GREEN + "You have obtained the cosmetic " + TextFormat.AQUA + cosmeticModel.getName());

                Hermonia.getInstance().animateBossbar(target, "&eYou have &6&lUNLOCKED&r&e the cosmetic &u" + cosmeticModel.getName());

                Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));
            }
        };

        new SimpleForm()
                .title("Gachapon")
                .content("Choose a category")
                .addButton(TextFormat.colorize("&l&sCommon Shot\n&r&g 500 coins"), _void -> submit.accept("common_shot"))
                .addButton(TextFormat.colorize("&l&5Uncommon Shot\n&r&g 1000 coins"), _void -> submit.accept("uncommon_shot"))
                .addButton(TextFormat.colorize("&l&6Rare Shot\n&r&g 2000 coins"), _void -> submit.accept("rare_shot"))
                .addButton(TextFormat.colorize("&l&2Lucky Shot\n&r&g 800 coins"), _void -> submit.accept("lucky_shot"))
                .addButton(TextFormat.colorize("&l&4Extreme Shot\n&r&g 1500 coins"), _void -> submit.accept("extreme_shot"))
                .send(target);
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

    private static void equip(@NonNull Player player, @NonNull String cosmeticName) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("The player has not been registered yet");
        }

        CosmeticModel cosmeticModel = CosmeticRegistry.getInstance().getCosmetic(cosmeticName);
        if (cosmeticModel == null) {
            player.sendMessage(TextFormat.RED + "The cosmetic does not exist");

            return;
        }

        String lastColor = TextFormat.getLastColors(TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + cosmeticModel.getCategory() + "-button")));
        if (lastColor.isEmpty()) lastColor = TextFormat.DARK_RED.toString();

        if (!profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) {
            if (cosmeticModel.getPrice() > profileModel.getCoins()) {
                player.sendMessage(TextFormat.RED + "You don't have enough coins to unlock this cosmetic");

                return;
            }

            profileModel.setCoins(profileModel.getCoins() - cosmeticModel.getPrice());
            profileModel.getUnlockedCosmetics().add(cosmeticModel.getName().toLowerCase());

            Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

            player.sendMessage(TextFormat.GREEN + "You have unlocked the cosmetic " + cosmeticModel.getName());

            Hermonia.getInstance().animateBossbar(player, "&eYou have &a&lUNLOCKED&r&e the cosmetic " + lastColor + cosmeticModel.getName());

            return;
        }

        profileModel.setCosmeticSelected(cosmeticModel.getName().toLowerCase());

        player.sendMessage(TextFormat.GREEN + "You have selected the cosmetic " + cosmeticModel.getName());

        ProfileRegistry.getInstance().setSkinCache(player.getLoginChainData().getXUID(), player.getSkin());
        Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(player.getLoginChainData().getXUID());
        if (originalSkin == null) {
            throw new IllegalStateException("The original skin is null");
        }

        Hermonia.getInstance().animateBossbar(player, "&eYou have &a&lSELECTED&r&e the cosmetic " + lastColor + cosmeticModel.getName());

        Promise.runAsync(() -> {
            Miwiklark.getRepository(ProfileModel.class).save(profileModel);

            new UpdatePlayerSkinAsyncTask(player, cosmeticModel.getName(), originalSkin).run();
        });
    }

    private static void cosmeticsFiltered(@NonNull Player player, @NonNull String categoryName) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            player.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        List<CosmeticModel> filtered = CosmeticRegistry.getInstance()
                .getCosmetics()
                .values()
                .stream()
                .filter(cosmeticModel -> cosmeticModel.getCategory().equalsIgnoreCase(categoryName))
                .toList();
        if (filtered.isEmpty()) {
            player.sendMessage(TextFormat.RED + "No cosmetics found for the category " + categoryName);

            return;
        }

        SimpleForm form = new SimpleForm()
                .title(TextFormat.BLUE + TextFormat.BOLD.toString() + categoryName.toUpperCase())
                .content("Select a cosmetic to select or unlock it");

        for (CosmeticModel cosmeticModel : filtered) {
            if (profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) continue;

            form.addButton(
                    TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.unlocked-button")
                            .replaceAll("<price>", String.valueOf(cosmeticModel.getPrice()))
                            .replaceAll("<cosmetic>", cosmeticModel.getName())
                    ),
                    _void -> equip(player, cosmeticModel.getName())
            );
        }

        form.addButton(TextFormat.DARK_RED + TextFormat.BOLD.toString() + "Back", _void -> showProfileForm(player));
        form.send(player);
    }

    public static void showProfileForm(@NonNull Player player) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(player.getLoginChainData().getXUID());
        if (profileModel == null) {
            throw new IllegalStateException("The player has not been registered yet");
        }

        Map<String, Integer> cosmeticsUnlocked = new HashMap<>();
        for (CosmeticModel cosmeticModel : CosmeticRegistry.getInstance().getCosmetics().values()) {
            if (!profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase())) continue;

            cosmeticsUnlocked.put(cosmeticModel.getCategory(), cosmeticsUnlocked.getOrDefault(cosmeticModel.getCategory(), 0) + 1);
        }

        new SimpleForm()
                .title("Profile")
                .content(TextFormat.GRAY + "Your coins: " + TextFormat.GOLD + profileModel.getCoins() + "\n" + TextFormat.GRAY + "Cosmetics Unlocked: " + (cosmeticsUnlocked.isEmpty() ? "None" : "\n" + cosmeticsUnlocked.entrySet().stream()
                        .map(entry -> TextFormat.GRAY + " - " + TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + entry.getKey().toLowerCase() + "-button", entry.getKey())) + TextFormat.GRAY + ": " + entry.getValue() + TextFormat.YELLOW + " (" + percentage(CosmeticRegistry.getInstance().getCosmeticsByCategory(entry.getKey()).size(), entry.getValue()) + "%%)")
                        .collect(Collectors.joining("\n")))
                )
                .addButton(
                        "Equip a cosmetic",
                        _void -> {
                            SimpleForm form = new SimpleForm()
                                    .title(TextFormat.BLUE + TextFormat.BOLD.toString() + "COSMETICS")
                                    .content("Select a category to view the cosmetics");

                            CosmeticRegistry.getInstance()
                                    .getCategories().stream()
                                    .filter(categoryModel -> !categoryModel.name().equalsIgnoreCase("weekly"))
                                    .sorted(Comparator.comparingInt(CategoryModel::priority))
                                    .forEach(categoryModel -> form.addButton(
                                            TextFormat.colorize("%s\n&8Unlocked: &t&l%s&r &8- Total: &l&t%s&r".formatted(
                                                    Hermonia.getInstance().getConfig().getString("cosmetics.form.category." + categoryModel.name().toLowerCase() + "-button", "Unknown"),
                                                    profileModel.getUnlockedCosmetics().stream()
                                                            .map(CosmeticRegistry.getInstance()::getCosmetic)
                                                            .filter(Objects::nonNull)
                                                            .filter(cosmeticModel -> cosmeticModel.getCategory().equalsIgnoreCase(categoryModel.name()))
                                                            .count(),
                                                    CosmeticRegistry.getInstance().getCosmeticsByCategory(categoryModel.name()).size()
                                            )),
                                            _void1 -> cosmeticsFiltered(player, categoryModel.name())
                                    ));

                            form.addButton(TextFormat.colorize("&4&lBack"), _void1 -> showProfileForm(player));
                            form.send(player);
                        })
                .addButton("Unequip current cosmetic", _void -> {
                    profileModel.setCosmeticSelected(null);

                    player.sendMessage(TextFormat.GREEN + "You have unequipped the cosmetic");

                    Promise.runAsync(() -> Miwiklark.getRepository(ProfileModel.class).save(profileModel));

                    Skin originalSkin = ProfileRegistry.getInstance().getSkinCache(player.getLoginChainData().getXUID());
                    if (originalSkin == null) {
                        throw new IllegalStateException("The original skin is null");
                    }

                    player.setSkin(originalSkin);
                })
                .send(player);
    }

    private static double percentage(int total, int current) {
        return new BigDecimal((current * 100.0) / total).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}