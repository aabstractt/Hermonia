package it.bitrule.hermonia.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.level.WeatherChangeEvent;
import lombok.NonNull;

public class WeatherChangeListener implements Listener {

    @EventHandler (priority = EventPriority.MONITOR)
    public void onWeatherChange(@NonNull WeatherChangeEvent ev) {
        if (!ev.toWeatherState()) return;

        ev.setCancelled();
    }
}