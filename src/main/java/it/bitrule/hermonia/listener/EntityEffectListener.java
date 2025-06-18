package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.effect.Effect;
import cn.nukkit.entity.effect.EffectType;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityEffectRemoveEvent;
import cn.nukkit.event.entity.EntityEffectUpdateEvent;
import it.bitrule.hermonia.Hermonia;
import lombok.NonNull;

public final class EntityEffectListener implements Listener {

    @EventHandler
    public void onEntityEffectUpdateEvent(@NonNull EntityEffectUpdateEvent ev) {
        if (!(ev.getEntity() instanceof Player source) || !source.isOnline()) return;

        Effect newEffect = ev.getNewEffect();
        if (!newEffect.getType().equals(EffectType.INVISIBILITY)) return;

        Effect oldEffect = ev.getOldEffect();
        if (oldEffect != null) return;

        Server.getInstance()
                .getScheduler()
                .scheduleTask(() -> Hermonia.getInstance().overwriteSkin(source));
    }

    @EventHandler
    public void onEntityEffectRemoveEvent(@NonNull EntityEffectRemoveEvent ev) {
        if (!(ev.getEntity() instanceof Player source) || !source.isConnected()) return;

        Effect effect = ev.getRemoveEffect();
        if (!effect.getType().equals(EffectType.INVISIBILITY)) return;

        Server.getInstance().getScheduler()
                .scheduleTask(() -> Hermonia.getInstance().overwriteSkin(source));
    }
}