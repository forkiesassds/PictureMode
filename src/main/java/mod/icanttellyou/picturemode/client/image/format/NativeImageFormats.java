package mod.icanttellyou.picturemode.client.image.format;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class NativeImageFormats {
    public static final Map<String, MapCodec<? extends NativeImageFormat>> FORMATS = new HashMap<>();
    public static final Codec<NativeImageFormat> CODEC = Codec.STRING
        .<MapCodec<? extends NativeImageFormat>>flatComapMap(FORMATS::get, NativeImageFormats::getFormat)
        //~ if <1.20.5 'Function.identity()' -> 'MapCodec::codec'
        .dispatch(NativeImageFormat::codec, Function.identity());

    static {
        FORMATS.put("png", PNGFormat.CODEC);
        FORMATS.put("jpg", JPGFormat.CODEC);
        FORMATS.put("tga", TGAFormat.CODEC);
        FORMATS.put("bmp", BMPFormat.CODEC);
    }

    private static DataResult<String> getFormat(MapCodec<? extends NativeImageFormat> format) {
        String type = FORMATS.entrySet().stream()
            .filter(f -> f.getValue().equals(format))
            .findFirst()
            .map(Map.Entry::getKey)
            .orElse(null);

        if (type == null)
            return DataResult.error(() -> format + " is not a registered format!");

        return DataResult.success(type);
    }
}
