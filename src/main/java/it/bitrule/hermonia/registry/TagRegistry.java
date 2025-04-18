package it.bitrule.hermonia.registry;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.TagModel;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class TagRegistry {

    @Getter private final static TagRegistry instance = new TagRegistry();

    /**
     * The tages loaded since the server started
     */
    private final @NonNull Map<String, TagModel> tags = new HashMap<>();

    public void loadAll() {
        Config config = new Config(new File(Hermonia.getInstance().getDataFolder(), "tags.yml"));
        for (String tagName : config.getKeys(false)) {
            ConfigSection tagSection = config.getSection(tagName);
            if (tagSection == null) continue;

            String format = tagSection.getString("format");
            String category = tagSection.getString("category");
            if (format == null || category == null) continue;

            this.tags.put(tagName.toLowerCase(), new TagModel(
                    tagName,
                    format,
                    category,
                    tagSection.getBoolean("suffix-ordered", false)
            ));
        }

        Hermonia.getInstance().getLogger().info("Loaded " + this.tags.size() + " tag(es)");
    }

    /**
     * Get a tag by its name
     * @param name The name of the tag
     * @return The tag
     */
    public @Nullable TagModel getUnsafeTag(@NonNull String name) {
        return this.tags.get(name.toLowerCase());
    }

    /**
     * Get all the tag names
     * @return The tag names
     */
    public @NonNull Collection<String> getTagNames() {
        return this.tags.keySet();
    }

    /**
     * Get all the tags
     * @return The tags
     */
    public @NonNull Collection<TagModel> getTags() {
        return this.tags.values();
    }
}