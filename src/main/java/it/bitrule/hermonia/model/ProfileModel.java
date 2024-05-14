package it.bitrule.hermonia.model;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor @Data
public final class ProfileModel implements IModel {

    /**
     * The identifier of the profile
     */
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
     * The unlocked cosmetics
     */
    private final @NonNull List<String> unlockedCosmetics = new ArrayList<>();

    /**
     * The selected cosmetic
     */
    @SerializedName("cosmetic_selected")
    private @Nullable String cosmeticSelected = null;
}