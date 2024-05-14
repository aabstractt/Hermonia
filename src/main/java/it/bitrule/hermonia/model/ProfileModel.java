package it.bitrule.hermonia.model;

import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class ProfileModel implements IModel {

    private final @NonNull String identifier;

    public static
}