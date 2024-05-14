package it.bitrule.hermonia;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.miwiklark.common.repository.Repository;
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

    private static @Nullable Repository<ProfileModel> profileRepository = null;

    /**
     * Get the profile repository
     * @return The profile repository
     */
    public static @NonNull Repository<ProfileModel> getProfileRepository() {
        if (profileRepository == null) {
            throw new IllegalStateException("The profile repository has not been initialized yet");
        }

        return profileRepository;
    }

    @Override
    public void onEnable() {
        instance = this;

        profileRepository = Miwiklark.addRepository(
            ProfileModel.class,
            "hermonia",
                "profiles"
        );
    }
}