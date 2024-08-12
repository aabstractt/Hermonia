package it.bitrule.hermonia.model;

import lombok.NonNull;

public record CategoryModel(
        @NonNull String name,
        int priority,
        int legendaryShotWidth,
        int rareShotWidth
) {

    public int width(boolean rare) {
        return rare ? rareShotWidth : legendaryShotWidth;
    }
}