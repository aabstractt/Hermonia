package it.bitrule.hermonia.components;

import lombok.NonNull;

import java.util.Map;

public record DeathContext(
        @NonNull String victimXUID,
        @NonNull String cause,
        @NonNull Map<String, Object> replacements
) { }