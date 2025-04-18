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
import java.util.Optional;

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
                    .url("http://ip-api.com/json/" + player.getAddress() + "?fields=proxy,status,hosting,message")
                    .build());
            try (final Response response = call.execute()) {
                ResponseBody body = response.body();
                if (body == null) {
                    throw new IllegalStateException("cannot read response body");
                }

                JsonObject jsonObject = Miwiklark.GSON.fromJson(body.charStream(), JsonObject.class);

                String status = Optional.ofNullable(jsonObject.get("status"))
                        .map(JsonElement::getAsString)
                        .orElse(null);
                if (status == null) {
                    throw new IllegalStateException("cannot read status element");
                }

                if (status.equalsIgnoreCase("fail")) {
                    String message = Optional.ofNullable(jsonObject.get("message"))
                            .map(JsonElement::getAsString)
                            .orElse(null);
                    if (message == null) {
                        throw new IllegalStateException("request failed but no message was provided");
                    }

                    throw new IllegalStateException("request failed with message: " + message);
                }

                JsonElement proxyElement = jsonObject.get("proxy");
                if (proxyElement == null) {
                    throw new IllegalStateException("cannot read proxy element");
                }

                JsonElement hostingElement = jsonObject.get("hosting");
                if (hostingElement == null) {
                    throw new IllegalStateException("cannot read hosting element");
                }

                Cause cause;
                if (proxyElement.getAsBoolean()) {
                    cause = Cause.PROXY;
                } else if (hostingElement.getAsBoolean()) {
                    cause = Cause.HOSTING;
                } else {
                    cause = Cause.NONE;
                }

                addressModel = new AddressModel(
                        player.getAddress(),
                        cause,
                        false
                );
                Miwiklark.getRepository(AddressModel.class).save(addressModel);

                if (cause == Cause.NONE) return;

                player.kick(TextFormat.RED + "Failed to process your information");
            } catch (IOException e) {
                player.kick(TextFormat.RED + "Unable to process your request due to timeout");
            } catch (IllegalStateException e) {
                player.kick(TextFormat.RED + "Failed while connecting to the server... Reason: " + e.getMessage());
            }
        });
    }
}