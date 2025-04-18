package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerChatEvent;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.hermonia.components.model.ProfileModel;
import it.bitrule.hermonia.components.model.TagModel;
import it.bitrule.hermonia.registry.ProfileRegistry;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.NonNull;

import java.util.Optional;

public final class PlayerChatListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onPlayerChatEvent(@NonNull PlayerChatEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        ProfileModel profileModel = ProfileRegistry.getInstance().getSafelyProfile(source.getLoginChainData().getXUID());
        if (profileModel == null) return;

        TagModel tagModel = Optional.ofNullable(profileModel.getTagSelected())
                .map(TagRegistry.getInstance()::getUnsafeTag)
                .orElse(null);

        boolean hasSubscription = DateUtils.parseDate(profileModel.getSubscriptionEndDate()) > System.currentTimeMillis();
        String prefix = Optional.ofNullable(profileModel.getSuffixTagSelected())
                .filter(s -> profileModel.isShowingSuffix() && hasSubscription)
                .orElse(tagModel != null ? tagModel.getFormat() : null);
        if (prefix == null) {
            prefix = "";
        } else {
            prefix += " ";
        }

        ev.setFormat(ev.getFormat()
                .replace("<first_tag>", TextFormat.colorize(prefix + "&r"))
                .replace("<subscription_prefix>", hasSubscription ? TextFormat.colorize(Hermonia.getInstance().getConfig().getString("subscription-prefix", "")) : "")
        );
    }
}