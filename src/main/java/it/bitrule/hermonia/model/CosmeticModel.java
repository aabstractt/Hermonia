package it.bitrule.hermonia.model;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class CosmeticModel {

    private final @NonNull String name;
    private final @NonNull String category;
    private final boolean enabled;

    private final int price;
}