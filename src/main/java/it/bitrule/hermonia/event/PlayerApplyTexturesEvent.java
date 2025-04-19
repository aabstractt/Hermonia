package it.bitrule.hermonia.event;

import cn.nukkit.Player;
import cn.nukkit.event.HandlerList;
import cn.nukkit.event.player.PlayerEvent;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;


public final class PlayerApplyTexturesEvent extends PlayerEvent {

    @Getter private static final HandlerList handlers = new HandlerList();

    private @Nullable String texture = null;

    public PlayerApplyTexturesEvent(@NonNull Player player, @NonNull String texture) {
        this.player = player;

        this.texture = texture;
    }

    /**
     * The texture to apply
     * @return the texture
     */
    public @Nullable String getTexture() {
        return this.texture;
    }

    /**
     * Set the texture to apply
     * @param texture the texture
     */
    public void setTexture(@NonNull String texture) {
        this.texture = texture;
    }
}