package it.bitrule.hermonia.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.level.ChunkLoadEvent;
import lombok.NonNull;

public class ChunkLoadListener implements Listener {

    @EventHandler
    public void onChunkLoadEvent(@NonNull ChunkLoadEvent ev) {
        for (int x = 0; x < 16; x++){
            for (int z = 0; z < 16; z++){
                if (ev.getChunk().getBiomeId(x, z) == 12) continue;

                ev.getChunk().setBiomeId(x, z, 12);
            }
        }
    }
}
