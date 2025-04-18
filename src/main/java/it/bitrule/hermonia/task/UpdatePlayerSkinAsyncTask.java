package it.bitrule.hermonia.task;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.entity.data.Skin;
import cn.nukkit.network.protocol.PlayerSkinPacket;
import it.bitrule.hermonia.Hermonia;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import okhttp3.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor @Data
public final class UpdatePlayerSkinAsyncTask implements Runnable {

    public final static @NonNull String MAIN_DIRECTORY = "/home/temp";

    public final static @NonNull OkHttpClient OK_HTTP_CLIENT = new OkHttpClient().newBuilder().build();

    private final @NonNull Player player;
    private final @NonNull String cosmeticName;

    private final @NonNull Skin originalSkin;

    /**
     * When an object implementing interface {@code Runnable} is used
     * to create a thread, starting the thread causes the object's
     * {@code run} method to be called in that separately executing
     * thread.
     * <p>
     * The general contract of the method {@code run} is that it may
     * take any action whatsoever.
     *
     * @see Thread#run()
     */
    @Override
    public void run() {
        Map<String, Object> body = new HashMap<>();
        body.put("cosmetic_name", this.cosmeticName);
        body.put("skin_data", this.originalSkin.getSkinData().data);

        Request request = new Request.Builder()
                .addHeader("X-Infinity-Secret", "91282314323")
                .url("http://127.0.0.1:9000/api/" + this.player.getLoginChainData().getXUID() + "/update")
                .post(new UpdateRequestBody(body))
                .build();

        try (final Response response = OK_HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Response body is null");
            }

            Skin skin = new Skin();
            skin.setSkinData(responseBody.bytes());
            skin.setSkinId(UUID.randomUUID().toString());
            skin.setCapeData(player.getSkin().getCapeData());
            skin.setGeometryName("geometry.humanoid.custom");
            skin.setGeometryData(readCosmeticFile(this.cosmeticName));

            this.player.setSkin(skin);

            PlayerSkinPacket skinPacket = new PlayerSkinPacket();
            skinPacket.uuid = this.player.getUniqueId();
            skinPacket.skin = skin;
            skinPacket.newSkinName = skin.getSkinId();
            skinPacket.oldSkinName = "";
            Server.broadcastPacket(Server.getInstance().getOnlinePlayers().values(), skinPacket);

        } catch (IOException e) {
            Hermonia.getInstance().getLogger().error("Failed to update the skin for " + this.player.getName(), e);
        }
    }

    public static String readCosmeticFile(String cosmeticName) throws IOException {
        Path filePath = Paths.get(MAIN_DIRECTORY, "textures", cosmeticName.toLowerCase(), "geometry.json");
        if (!filePath.toFile().exists()) {
            throw new IllegalArgumentException("Cosmetic file not found");
        }

        String fileContents = new String(Files.readAllBytes(filePath));
        if (fileContents.isEmpty()) {
            throw new IllegalArgumentException("Invalid cosmetic file");
        }

        return fileContents;
    }
}

