package it.bitrule.hermonia.event;

import cn.nukkit.Player;
import cn.nukkit.event.HandlerList;
import cn.nukkit.event.player.PlayerEvent;
import lombok.Getter;
import lombok.NonNull;

import java.util.Map;

public final class PlayerApplyTexturesEvent extends PlayerEvent {

    @Getter private static final HandlerList handlers = new HandlerList();

    private final @NonNull Map<Integer, String> textures;

    public PlayerApplyTexturesEvent(@NonNull Player player, @NonNull Map<Integer, String> textures) {
        this.player = player;

        this.textures = textures;
    }

    /**
     * Get the textures selected by their body part
     * @return The textures selected by their body part
     */
    public @NonNull Map<Integer, String> getTextures() {
        return this.textures;
    }
}