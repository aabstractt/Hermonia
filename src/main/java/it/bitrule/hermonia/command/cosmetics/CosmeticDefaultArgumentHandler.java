package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import com.denzelcode.form.window.SimpleWindowForm;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.listener.SimpleFormButtonClickListener;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.plorex.commands.abstraction.DefaultHandler;
import it.bitrule.plorex.commands.actor.CommandActor;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CosmeticDefaultArgumentHandler implements DefaultHandler {

    @Override
    public void submit(@NonNull CommandActor commandActor, @Nullable String s) {
        Player source = commandActor.toPlayer().orElse(null);
        if (source == null) {
            commandActor.sendMessage(TextFormat.RED + "This command can only be executed by a player");

            return;
        }

        SimpleFormButtonClickListener.showProfileForm(source);

        /*source.showFormWindow(FormAPI.simpleWindowForm("main-form", "Cosmetics", SimpleFormButtonClickListener.getContent(source))
                .addButton("profile", "Profile")
                .addButton("categories", "Buy cosmetics")
        );*/
    }

    public static void showCosmetics(@NonNull Player source, @NonNull String categoryName, boolean locked) {
        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) {
            source.sendMessage(TextFormat.RED + "You have not been registered yet");

            return;
        }

        List<CosmeticModel> cosmeticsFiltered = CosmeticRegistry.getInstance()
                .getCosmetics()
                .values()
                .stream()
                .filter(cosmeticModel -> cosmeticModel.getCategory().equalsIgnoreCase(categoryName))
                .toList();
        if (cosmeticsFiltered.isEmpty()) {
            source.sendMessage(TextFormat.RED + "No cosmetics found for the category " + categoryName);

            return;
        }

        SimpleWindowForm simpleWindowForm = FormAPI.simpleWindowForm(
                (locked ? "locked" : "unlocked") + "-" + categoryName + "-cosmetics",
                TextFormat.BLUE + TextFormat.BOLD.toString() + categoryName.toUpperCase(),
                "Select a cosmetic to select or unlock it"
        );

        for (CosmeticModel cosmeticModel : cosmeticsFiltered) {
            boolean isUnlocked = profileModel.getUnlockedCosmetics().contains(cosmeticModel.getName().toLowerCase());
            if (locked && isUnlocked) continue;
            if (!locked && !isUnlocked) continue;

            simpleWindowForm.addButton(cosmeticModel.getName(), TextFormat.colorize(Hermonia.getInstance().getConfig().getString("cosmetics.form." + (locked ? "" : "un") + "locked-button")
                    .replaceAll("<price>", String.valueOf(cosmeticModel.getPrice()))
                    .replaceAll("<cosmetic>", cosmeticModel.getName())
            ));
        }

        simpleWindowForm.addButton("cosmetics-back", TextFormat.DARK_RED + TextFormat.BOLD.toString() + "Back");

        source.showFormWindow(simpleWindowForm);
    }
}