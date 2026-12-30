package mod.icanttellyou.picturemode.util;

import com.mojang.serialization.MapCodec;

import java.util.Optional;

public final class CodecUtil {
    private CodecUtil() {}

    public static <T> MapCodec<T> populateIfAbsent(MapCodec<Optional<T>> codec, T defaultValue) {
        return codec.xmap(o -> o.orElse(defaultValue), Optional::ofNullable);
    }
}
