package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.EntityHuman;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.network.protocol.PlayerSkinPacket;
import cn.nukkit.utils.TextFormat;
import it.bitrule.hermonia.components.SkinProcessor;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.JavaUtils;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.util.UUID;

public final class SkinArgument extends Argument {

    public SkinArgument() {
        super(
                "skin",
                new String[]{},
                ArgumentSpec.of(
                        "/cosmetics skin <id> <skin>",
                        Predicates.is(2),
                        ArgumentSpec.integer("id", false),
                        ArgumentSpec.string("skin", false)
                ),
                new PermissionSpec("hermonia.command.cosmetics.skin", "You do not have permissions to use this")
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        Player source = commandActor.toPlayer().orElse(null);
        if (source == null) {
            commandActor.sendMessage(TextFormat.RED + "This command can only be executed by a player");

            return;
        }

        Integer id = JavaUtils.parseNumeric(args[0]);
        if (id == null) {
            commandActor.sendMessage(TextFormat.RED + "The id must be a number");

            return;
        }

        Entity entity = source.getLevel().getEntity(id);
        if (!(entity instanceof EntityHuman)) {
            commandActor.sendMessage(TextFormat.RED + "The entity with the id " + id + " is not a player");

            return;
        }

        File mainFile = new File(SkinProcessor.TMP_DIR + "/server/" + args[1].toLowerCase());
        if (!mainFile.isDirectory()) {
            commandActor.sendMessage(TextFormat.RED + "The id " + id + " does not exist");

            return;
        }

        if (!new File(mainFile, "img.png").exists()) {
            commandActor.sendMessage(TextFormat.RED + "The skin for the id " + id + " does not exist");

            return;
        }

        if (!new File(mainFile, "geo.json").exists()) {
            commandActor.sendMessage(TextFormat.RED + "The geometry for the id " + id + " does not exist");

            return;
        }

        Promise.runAsync(() -> {
            try {
                String fileContents = new String(Files.readAllBytes(new File(mainFile, "geo.json").toPath()));
                if (fileContents.isEmpty()) {
                    throw new IllegalArgumentException("Invalid cosmetic file");
                }

                Skin skin = new Skin();
                skin.setSkinData(ImageIO.read(new File(mainFile, "img.png")));

                skin.setSkinId(UUID.randomUUID().toString());
                skin.setCapeData(new byte[0]);
                skin.setGeometryName("geometry.gachapon.infinity");
                skin.setGeometryData(fileContents);

                ((EntityHuman) entity).setSkin(skin);

                PlayerSkinPacket playerSkinPacket = new PlayerSkinPacket();
                playerSkinPacket.uuid = entity.getUniqueId();
                playerSkinPacket.newSkinName = skin.getSkinId();
                playerSkinPacket.oldSkinName = skin.getSkinId();
                playerSkinPacket.skin = skin;

                for (Player viewer : entity.getViewers().values()) {
                    viewer.dataPacket(playerSkinPacket);
                }
            } catch (Exception e) {
                commandActor.sendMessage(TextFormat.RED + "An error occurred while processing the skin: " + e.getMessage());
                e.printStackTrace(System.err);
            }
        });
    }
}