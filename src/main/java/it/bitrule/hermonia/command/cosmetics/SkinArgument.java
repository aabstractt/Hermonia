package it.bitrule.hermonia.command.cosmetics;

import cn.nukkit.Player;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.EntityHuman;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.network.protocol.PlayerSkinPacket;
import cn.nukkit.utils.TextFormat;
import com.google.common.collect.ImmutableMap;
import it.bitrule.hermonia.task.UpdatePlayerSkinAsyncTask;
import it.bitrule.hermonia.task.UpdateRequestBody;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.JavaUtils;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.File;
import java.io.IOException;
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

        File mainFile = new File(UpdatePlayerSkinAsyncTask.MAIN_DIRECTORY + "/server/" + args[1].toLowerCase());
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
            Request request = new Request.Builder()
                    .addHeader("X-Infinity-Secret", "91282314323")
                    .url("http://127.0.0.1:9000/api/bytes")
                    .post(new UpdateRequestBody(ImmutableMap.<String, Object>builder()
                            .put("name", args[1].toLowerCase())
                            .build()
                    ))
                    .build();

            try (final Response response = UpdatePlayerSkinAsyncTask.OK_HTTP_CLIENT.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response);
                }

                ResponseBody responseBody = response.body();
                if (responseBody == null) {
                    throw new IOException("Response body is null");
                }

                String fileContents = new String(Files.readAllBytes(new File(mainFile, "geo.json").toPath()));
                if (fileContents.isEmpty()) {
                    throw new IllegalArgumentException("Invalid cosmetic file");
                }

                Skin skin = new Skin();
                skin.setSkinData(responseBody.bytes());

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

                playerSkinPacket.premium = false;

                for (Player viewer : entity.getViewers().values()) {
                    viewer.dataPacket(playerSkinPacket.clone());
                }
            } catch (Exception e) {
                source.sendMessage(TextFormat.RED + "Failed to update the skin for the id " + id);
            }
        });
    }
}