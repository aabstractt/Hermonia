package it.bitrule.hermonia.registry;

import cn.nukkit.entity.data.Skin;
import it.bitrule.hermonia.model.ProfileModel;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileRegistry {

    @Getter private final static @NonNull ProfileRegistry instance = new ProfileRegistry();

    private final @NonNull Map<String, ProfileModel> profiles = new ConcurrentHashMap<>();
    /**
     * The skin cache
     */
    private final @NonNull Map<String, Skin> skinCache = new ConcurrentHashMap<>();

    /**
     * Get the skin cache of a player
     * @param identifier the identifier of the player
     * @return the skin cache
     */
    public @Nullable Skin getSkinCache(@NonNull String identifier) {
        return this.skinCache.get(identifier);
    }

    /**
     * Set the skin cache of a player
     * @param identifier the identifier of the player
     * @param skin the skin cache
     */
    public void setSkinCache(@NonNull String identifier, @NonNull Skin skin) {
        if (this.skinCache.containsKey(identifier)) return;

        this.skinCache.put(identifier, skin);
    }

    /**
     * Register a new profile
     * @param profileModel the profile to register
     */
    public void registerNewProfile(@NonNull ProfileModel profileModel) {
        if (this.profiles.containsKey(profileModel.getIdentifier())) {
            throw new IllegalStateException("The profile for " + profileModel.getIdentifier() + " has already been registered");
        }

        this.profiles.put(profileModel.getIdentifier(), profileModel);
    }

    /**
     * Unload the cache of a profile
     * @param identifier the identifier of the profile
     */
    public void unloadProfile(@NonNull String identifier) {
        this.profiles.remove(identifier);

        this.skinCache.remove(identifier);
    }

    /**
     * Get a profile by identifier
     * @param identifier the identifier of the profile
     * @return the profile
     */
    public @Nullable ProfileModel getSafelyProfile(@NonNull String identifier) {
        return this.profiles.get(identifier);
    }
}