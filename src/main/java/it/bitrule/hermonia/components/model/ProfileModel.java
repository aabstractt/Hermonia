package it.bitrule.hermonia.components.model;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor @Data
public final class ProfileModel implements IModel {

    /**
     * The identifier of the profile
     */
    @SerializedName("_id")
    private final @NonNull String identifier;

    /**
     * The unlocked tags
     */
    private final @NonNull List<String> unlockedTags = new ArrayList<>();
    /**
     * The selected tag
     */
    @SerializedName("tag_selected")
    private @Nullable String tagSelected = null;
    /**
     * This is a tag but the position is for the suffix
     */
    @SerializedName("suffix_tag_selected")
    private @Nullable String suffixTagSelected = null;
    /**
     * The suffix changed at
     */
    @SerializedName("suffix_changed_at")
    private @Nullable String suffixChangedAt = null;
    /**
     * The showing suffix
     */
    @SerializedName("showing_suffix")
    private boolean showingSuffix = true;
    /**
     * The unlocked cosmetics
     */
    private final @NonNull List<String> unlockedCosmetics = new ArrayList<>();
    /**
     * The textures selected by their body part
     */
    @SerializedName("textures_selected")
    private @NonNull Map<Integer, String> texturesSelected = new HashMap<>();

    /**
     * The death messages unlocked
     */
    private final @NonNull List<String> unlockedMessages = new ArrayList<>();
    /**
     * The selected death message
     */
    private @Nullable String messageSelected = null;

    /**
     * The coins of the profile
     */
    private int coins = 0;

    /**
     * The subscription end date
     */
    @SerializedName("subscription_end_date")
    private @Nullable String subscriptionEndDate = null;
}