package it.bitrule.hermonia.model.misc;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;

@Data
public final class AddressModel implements IModel {

    public enum Cause {
        // If the ip-api returns as proxy true
        PROXY,
        // If the ip-api returns as hosting true
        HOSTING,
        // if none is bad
        NONE
    }

    /**
     * The identifier of the address
     */
    @SerializedName("_id")
    private final @NonNull String identifier;
    /**
     * The cause of the address
     */
    private final @NonNull Cause cause;
    /**
     * If the address can be bypassed
     */
    private final boolean bypass;
}