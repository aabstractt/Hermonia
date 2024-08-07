package it.bitrule.hermonia.task;

import it.bitrule.miwiklark.common.Miwiklark;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.BufferedSink;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class UpdateRequestBody extends RequestBody {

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