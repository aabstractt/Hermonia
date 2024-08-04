package it.bitrule.hermonia.task;

import cn.nukkit.Player;
import cn.nukkit.entity.data.Skin;
import com.google.common.collect.ImmutableMap;
import it.bitrule.hermonia.Hermonia;
import it.bitrule.miwiklark.common.Miwiklark;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import okio.BufferedSink;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        Request request = new Request.Builder()
                .addHeader("X-Infinity-Secret", "91282314323")
                .url("http://127.0.0.1:9000/api/" + this.player.getLoginChainData().getXUID() + "/update")
                .post(new UpdateRequestBody(ImmutableMap.<String, Object>builder()
                        .put("skin_data", this.originalSkin.getSkinData().data)
                        .put("cosmetic_name", this.cosmeticName)
                        .build()
                ))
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

            player.setSkin(skin);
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

@RequiredArgsConstructor
class UpdateRequestBody extends RequestBody {

    private final @NonNull Map<String, Object> data;

    @Nullable
    @Override
    public MediaType contentType() {
        return MediaType.parse("application/json");
    }

    @Override
    public void writeTo(@NotNull BufferedSink bufferedSink) throws IOException {
        bufferedSink.writeUtf8(Miwiklark.GSON.toJson(this.data));
    }
}