package it.bitrule.hermonia.components.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

@AllArgsConstructor @Getter
public final class TagModel {

    /**
     * The name of the tag
     */
    private final @NonNull String name;
    /**
     * The format of the tag
     */
    private final @NonNull String format;
    /**
     * The category of the tag
     */
    private final @NonNull String category;
    /**
     * If the tag is ordered by suffix
     * So the tag will be displayed after the suffix
     */
    private final boolean suffixOrdered;
}