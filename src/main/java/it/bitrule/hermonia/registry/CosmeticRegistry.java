package it.bitrule.hermonia.registry;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.hermonia.model.CosmeticModel;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import lombok.Getter;
import lombok.NonNull;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class CosmeticRegistry {

    @Getter private final static CosmeticRegistry instance = new CosmeticRegistry();

    /**
     * The cosmetics loaded since the server started
     */
    @Getter private final @NonNull Map<String, CosmeticModel> cosmetics = new HashMap<>();

    @Getter private final @NonNull Set<String> categories = new HashSet<>();

    public void loadAll() {
        Config config = new Config(UpdatePlayerSkinAsyncTask.MAIN_DIRECTORY + "/cosmetics.yml");
        for (String categoryName : config.getKeys(false)) {
            ConfigSection categorySection = config.getSection(categoryName);
            if (categorySection == null) continue;

            for (String cosmeticName : categorySection.getKeys(false)) {
                ConfigSection cosmeticSection = categorySection.getSection(cosmeticName);
                if (cosmeticSection == null) continue;

                this.cosmetics.put(cosmeticName.toLowerCase(), new CosmeticModel(
                    cosmeticName,
                    categoryName,
                    cosmeticSection.getInt("price", 0)
                ));
            }

            this.categories.add(categoryName);
        }
    }

    public @Nullable CosmeticModel getCosmetic(@NonNull String name) {
        return this.cosmetics.get(name.toLowerCase());
    }
}