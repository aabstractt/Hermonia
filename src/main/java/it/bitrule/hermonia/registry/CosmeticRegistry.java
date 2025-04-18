package it.bitrule.hermonia.registry;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.hermonia.components.SkinProcessor;
import it.bitrule.hermonia.components.model.CategoryModel;
import it.bitrule.hermonia.components.model.CosmeticModel;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class CosmeticRegistry {

    @Getter private final static CosmeticRegistry instance = new CosmeticRegistry();

    /**
     * The cosmetics loaded since the server started
     */
    @Getter private final @NonNull Map<String, CosmeticModel> cosmetics = new HashMap<>();

    @Getter private final @NonNull Set<CategoryModel> categories = new HashSet<>();

    public void loadAll() {
        Config config = new Config(SkinProcessor.TMP_DIR+ "/cosmetics.yml");
        for (String categoryName : config.getKeys(false)) {
            ConfigSection categorySection = config.getSection(categoryName);
            if (categorySection == null) continue;

            ConfigSection valuesSection = categorySection.getSection("values");
            if (valuesSection == null) continue;

            for (String cosmeticName : valuesSection.getKeys(false)) {
                ConfigSection cosmeticSection = valuesSection.getSection(cosmeticName);
                if (cosmeticSection == null) continue;

                this.cosmetics.put(cosmeticName.toLowerCase(), new CosmeticModel(
                        cosmeticName,
                        categoryName,
                        cosmeticSection.getBoolean("enabled", true),
                        cosmeticSection.getInt("price", 0),
                        cosmeticSection.getInt("body-part", 0)
                ));
            }

            this.categories.add(new CategoryModel(
                    categoryName,
                    categorySection.getInt("priority", 0),
                    categorySection.getInt("legendary-width", 0),
                    categorySection.getInt("rare-width", 0)
            ));
        }
    }

    public @NonNull List<CosmeticModel> getCosmeticsByCategory(@NonNull String category) {
        List<CosmeticModel> cosmetics = new ArrayList<>();
        for (CosmeticModel cosmetic : this.cosmetics.values()) {
            if (!cosmetic.category().equalsIgnoreCase(category)) continue;

            cosmetics.add(cosmetic);
        }

        return cosmetics;
    }

    public @Nullable CosmeticModel getCosmetic(@NonNull String name) {
        return this.cosmetics.get(name.toLowerCase());
    }
}