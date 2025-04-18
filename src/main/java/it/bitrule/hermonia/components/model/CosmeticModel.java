package it.bitrule.hermonia.components.model;

import lombok.NonNull;

/**
 * @param bodyPart The body part of the cosmetic
 */
public record CosmeticModel(
        @NonNull String name,
        @NonNull String category,
        boolean enabled,
        int price,
        int bodyPart
) { }