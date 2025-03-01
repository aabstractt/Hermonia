package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.entity.Attribute;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.server.DataPacketReceiveEvent;
import cn.nukkit.event.server.DataPacketSendEvent;
import cn.nukkit.item.Item;
import cn.nukkit.network.protocol.*;
import it.bitrule.hermonia.Hermonia;
import lombok.NonNull;

import java.util.stream.Stream;


public class ChunkLoadListener implements Listener {

    @EventHandler
    public void onDataPacketSendEvent(@NonNull DataPacketSendEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        DataPacket packet = ev.getPacket();
        if (packet instanceof LevelChunkPacket chunkPacket) {
            if (chunkPacket.subChunkCount == 0) {
                throw new IllegalStateException("Unable to send empty chunk");
            }
        } else if (packet instanceof UpdateAttributesPacket updateAttributesPacket) {
            if (source.getAbsorption() <= 0.0) return;

            Attribute[] entries;
            if (Stream.of(updateAttributesPacket.entries).anyMatch(attribute -> attribute.getId() == Attribute.ABSORPTION)) {
                entries = Stream.of(((UpdateAttributesPacket) packet).entries)
                        .filter(attribute -> attribute.getId() != Attribute.ABSORPTION)
                        .toArray(Attribute[]::new);
            } else {
                entries = ((UpdateAttributesPacket) packet).entries;
            }

            Attribute[] newEntries = new Attribute[entries.length + 1];
            System.arraycopy(entries, 0, newEntries, 0, entries.length);

            newEntries[newEntries.length - 1] = Attribute.getAttribute(Attribute.ABSORPTION).setValue(source.getAbsorption());

            updateAttributesPacket.entries = newEntries;
        }
    }

    @EventHandler
    public void onDataPacketReceiveEvent(@NonNull DataPacketReceiveEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        DataPacket packet = ev.getPacket();

        /*if (packet instanceof EntityEventPacket) {
            if (((EntityEventPacket) packet).event == 57 && ((EntityEventPacket) packet).data == 16973824) {
                ev.setCancelled();

                source.kick("Unable to execute event");

                Hermonia.getInstance().getLogger().warning("EntityEventPacket: " + ((EntityEventPacket) packet).event + ", " + ((EntityEventPacket) packet).data);
            }
        } else if (packet instanceof MobArmorEquipmentPacket) {
            for (Item slot : ((MobArmorEquipmentPacket) packet).slots) {
                if (!slot.isNull() || slot.getNamedTag() == null) continue;

                if (!slot.getNamedTag().isEmpty()) {
                    source.kick("Unable to equip item");
                }
            }
        } else if (packet instanceof MobEquipmentPacket) {
            Item item = ((MobEquipmentPacket) packet).item;
            if (!item.isNull() || item.getNamedTag() == null) return;

            if (!item.getNamedTag().isEmpty()) {
                source.kick("Unable to equip item");
            }
        }*/

        if (packet instanceof PlayerSkinPacket) {
            Hermonia.getInstance().getLogger().warning("Skin size = " + ((PlayerSkinPacket) packet).skin.getSkinData().data.length + ", Max size = " + Skin.SKIN_128_128_SIZE);

            ev.setCancelled();
        }

        if (!source.getName().equalsIgnoreCase("pktufly")) return;

        System.out.println(source.getName() + " = DataPacketReceiveEvent: " + packet.toString());
        if (packet instanceof EntityEventPacket) {
            if (((EntityEventPacket) packet).event == 57) {
                ev.setCancelled();
            }
            Hermonia.getInstance().getLogger().warning("EntityEventPacket: " + ((EntityEventPacket) packet).event + ", " + ((EntityEventPacket) packet).data);

            ev.setCancelled();
        } else if (packet instanceof MobArmorEquipmentPacket) {
            for (Item slot : ((MobArmorEquipmentPacket) packet).slots) {
                if (!slot.isNull() || slot.getNamedTag() == null) continue;

                if (!slot.getNamedTag().isEmpty()) {
                    source.kick("Unable to equip item");
                }
            }
        } else if (packet instanceof MobEquipmentPacket) {
            Item item = ((MobEquipmentPacket) packet).item;
            if (!item.isNull() || item.getNamedTag() == null) return;

            if (!item.getNamedTag().isEmpty()) {
                source.kick("Unable to equip item");
            }
        }
    }
}
