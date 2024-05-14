package it.bitrule.hermonia;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class Hermonia extends PluginBase {

    @Getter private static @Nullable Hermonia instance = null;

    public static @NonNull Hermonia getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Hermonia has not been initialized yet");
        }

        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        Miwiklark.addRepository(
                ProfileModel.class,
                "hermonia",
                "profiles"
        );

        TagRegistry.getInstance().loadAll();
    }
}