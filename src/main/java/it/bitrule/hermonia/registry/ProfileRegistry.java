package it.bitrule.hermonia.registry;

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