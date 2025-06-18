package it.bitrule.hermonia.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerLoginEvent;
import cn.nukkit.utils.TextFormat;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.bitrule.hermonia.components.AddressModel;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;
import okhttp3.*;

import java.io.IOException;

import static it.bitrule.hermonia.components.AddressModel.*;

public final class PlayerAsyncPreLoginListener implements Listener {

    private final @NonNull OkHttpClient okHTTP = new OkHttpClient().newBuilder().build();

    @EventHandler
    public void onPlayerLoginEvent(@NonNull PlayerLoginEvent ev) {
        Player player = ev.getPlayer();
        if (!player.isConnected()) return;

        Promise.runAsync(() -> {
            AddressModel addressModel = Miwiklark.getRepository(AddressModel.class)
                    .findOne(player.getAddress())
                    .orElse(null);
            if (addressModel != null) {
                if (addressModel.getCause().equals(Cause.NONE) || addressModel.isBypass()) return;

                player.kick(TextFormat.RED + "Unable to process your information");

                return;
            }

            Call call = okHTTP.newCall(new Request.Builder()
                    .url("https://connection.antivpn.io/api/check?ip=" + player.getAddress())
                    .addHeader("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.eyJ1aWQiOiI2N2U5MjJjYmVmZWE4M2ZjZjYxM2U0MDYiLCJvd25lciI6ImRpc2NvcmR8MzEzMDA3MDgyMjg0NTE1MzQ5IiwiaWF0IjoxNzQzMzMyMDQzLCJleHAiOjIzNzQ0ODQwNDN9.6xaD-h-luly6KSgEbyxWng-IxrE2D_9Gqh46D0hUQ3g")
                    .build());
            try (final Response response = call.execute()) {
                ResponseBody body = response.body();
                if (body == null) {
                    throw new IllegalStateException("cannot read response body");
                }

                String responseBody = body.string();
                if (responseBody.equals("No session")) {
                    System.out.println("No session");

                    return;
                }

                JsonObject jsonObject = Miwiklark.GSON.fromJson(responseBody, JsonObject.class);
                JsonElement valueJsonObject = jsonObject.get("VPN");
                if (valueJsonObject == null) {
                    throw new IllegalStateException("cannot read response body");
                }

                addressModel = new AddressModel(
                        player.getAddress(),
                        valueJsonObject.getAsBoolean() ? Cause.PROXY : Cause.NONE,
                        false
                );
                Miwiklark.getRepository(AddressModel.class).save(addressModel);

                if (!valueJsonObject.getAsBoolean()) return;

                player.kick(TextFormat.RED + "Failed to process your information");
            } catch (IOException e) {
                player.kick(TextFormat.RED + "Unable to process your request due to timeout");
            } catch (IllegalStateException e) {
                player.kick(TextFormat.RED + "Failed while connecting to the server... Reason: " + e.getMessage());
            }
        });
    }
}