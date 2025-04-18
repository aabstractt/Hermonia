package it.bitrule.hermonia.registry;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.hermonia.components.DeathContext;
import it.bitrule.hermonia.components.model.ProfileModel;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileRegistry {

    @Getter private final static @NonNull ProfileRegistry instance = new ProfileRegistry();

    private final @NonNull Map<String, ProfileModel> profiles = new ConcurrentHashMap<>();

    private final @NonNull Map<String, Map<String, String>> causeMessage = new HashMap<>();
    /**
     * The selection of the online players
     */
    private final @NonNull Map<String, String> players = new HashMap<>();

    public void loadAll() {
        Config config = new Config("/home/updates/death-messages.yml");
        for (String key : config.getKeys(false)) {
            ConfigSection mainSection = config.getSection(key);
            if (mainSection == null) {
                throw new IllegalStateException("The section " + key + " is not set");
            }

            Map<String, String> causes = new HashMap<>();
            for (String cause : mainSection.getKeys(false)) {
                ConfigSection causeSection = mainSection.getSection(cause);
                if (causeSection == null) {
                    throw new IllegalStateException("The section " + cause + " is not set");
                }

                for (String type : causeSection.getKeys(false)) causes.put(cause + "_" + type, causeSection.getString(type));
            }

            if (causes.isEmpty()) {
                throw new IllegalStateException("The section " + key + " is empty");
            }

            this.causeMessage.put(key, causes);
        }
    }

    /**
     * The message to send when the entity dies
     * @param context The context of the death
     */
    public @Nullable String desiredMessage(@NonNull DeathContext context) {
        String selection = this.players.get(context.victimXUID());
        if (selection == null) selection = "default";

        Map<String, String> causes = this.causeMessage.get(selection);
        if (causes == null) return null;

        String message = causes.get(context.cause());
        if (message == null) return null;

        for (Map.Entry<String, String> entry : causes.entrySet()) {
            message = message.replace("<" + entry.getKey() + ">", entry.getValue());
        }

        return message;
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