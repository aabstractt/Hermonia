package it.bitrule.hermonia.model;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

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