package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerDeathEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.components.DeathContext;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.stray.server.event.PlayerKillerEvent;
import it.bitrule.stray.server.event.PlayerKillsCounterEvent;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public final class PlayerDeathListener implements Listener {

    /**
     * Handle the player death event.
     * @param ev The event.
     */
    @EventHandler
    public void onPlayerDeathEvent(@NonNull PlayerDeathEvent ev) {
        Player victim = ev.getEntity();
        if (victim == null || !victim.isOnline()) return;

        PlayerKillsCounterEvent victimKillsCounterEvent = new PlayerKillsCounterEvent(victim);
        Server.getInstance().getPluginManager().callEvent(victimKillsCounterEvent);

        Map<String, Object> replacements = new HashMap<>();
        replacements.put("victim", victim.getName());
        replacements.put("victim_kills", victimKillsCounterEvent.getKills());

        PlayerKillerEvent playerKillerEvent = new PlayerKillerEvent(victim);
        Server.getInstance().getPluginManager().callEvent(playerKillerEvent);

        Player killer = playerKillerEvent.getKiller();
        if (killer != null) {
            PlayerKillsCounterEvent killerKillsCounterEvent = new PlayerKillsCounterEvent(killer);
            Server.getInstance().getPluginManager().callEvent(killerKillsCounterEvent);

            replacements.put("killer", killer.getName());
            replacements.put("killer_kills", killerKillsCounterEvent.getKills() + 1);
            replacements.put("hand-item", Optional.of(killer.getInventory().getItemInHand())
                    .filter(item -> !item.isNull())
                    .map(item -> " using " + item.getDisplayName())
                    .orElse("")
            );
        }

        // Search
        String message = ProfileRegistry.getInstance().desiredMessage(new DeathContext(
                (killer != null ? killer : victim).getLoginChainData().getXUID(),
                victim.getLastDamageCause().getCause().name().toLowerCase() + "_with" + (killer != null ? "" : "out"),
                replacements
        ));
        if (message == null) {
            throw new IllegalStateException("Unable to find a message for the death event");
        }

        ev.setDeathMessage("");

        message = TextFormat.colorize(message);
        for (Player target : Server.getInstance().getOnlinePlayers().values()) {
            if (target == null || !target.isOnline()) continue;

            target.sendMessage(message);
        }
    }
}