package mod.icanttellyou.picturemode.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mod.icanttellyou.picturemode.PictureMode;
import mod.icanttellyou.picturemode.client.image.format.NativeImageFormat;
import mod.icanttellyou.picturemode.client.image.format.NativeImageFormats;
import mod.icanttellyou.picturemode.client.image.format.PNGFormat;
import mod.icanttellyou.picturemode.client.image.screenshot.ScreenshotSettings;
import mod.icanttellyou.picturemode.util.CodecUtil;
import mod.icanttellyou.picturemode.util.LoggingUtil;
import org.slf4j.event.Level;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public record PictureModeClientConfig(
    boolean buttonInPauseMenu,
    boolean preserveSettings,
    NativeImageFormat format,
    ScreenshotSettings screenshotSettings
) {
    public static final Codec<PictureModeClientConfig> CODEC =
        RecordCodecBuilder.create(instance -> instance.group(
            CodecUtil.populateIfAbsent(Codec.BOOL.optionalFieldOf("button_in_pause_menu"), true)
                .forGetter(PictureModeClientConfig::buttonInPauseMenu),
            CodecUtil.populateIfAbsent(Codec.BOOL.optionalFieldOf("preserve_settings"), false)
                .forGetter(PictureModeClientConfig::preserveSettings),
            NativeImageFormats.CODEC.fieldOf("format")
                .forGetter(PictureModeClientConfig::format),
            ScreenshotSettings.CODEC.fieldOf("screenshot_settings")
                .forGetter(PictureModeClientConfig::screenshotSettings)
        ).apply(instance, PictureModeClientConfig::new));

    public PictureModeClientConfig() {
        this(
            true,
            false,
            PNGFormat.INSTANCE,
            new ScreenshotSettings(0, 0, 1.0F, 5)
        );
    }

    private final static String CONFIG_PATH = PictureMode.MOD_ID + "/" + PictureMode.MOD_ID + "_client.json";

    public static PictureModeClientConfig loadData(Object data) {
        DataResult<Pair<PictureModeClientConfig, Object>> result = CODEC.decode(JavaOps.INSTANCE, data);

        if (result.error().isPresent()) {
            LoggingUtil.log(Level.ERROR, "Encountered error parsing config data: {}",
                result.error().orElseThrow().message());
        }

        return result.result()
            .map(Pair::getFirst)
            .orElseGet(PictureModeClientConfig::new);
    }

    public static PictureModeClientConfig readConfig(Path configDir) {
        Path configFile = configDir.resolve(CONFIG_PATH);
        try (BufferedReader reader = Files.newBufferedReader(configFile)) {
            DataResult<Pair<PictureModeClientConfig, JsonElement>> result =
                CODEC.decode(JsonOps.INSTANCE, new Gson().fromJson(reader, JsonElement.class));

            if (result.error().isPresent()) {
                LoggingUtil.log(Level.ERROR, "Encountered error parsing config file: {}",
                    result.error().orElseThrow().message());
            }

            return result.result()
                .map(Pair::getFirst)
                .orElseGet(PictureModeClientConfig::new);
        } catch (IOException e) {
            return new PictureModeClientConfig();
        }
    }

    public Object getConfigData() {
        DataResult<Object> encodedConfig = CODEC.encodeStart(JavaOps.INSTANCE, this);
        if (encodedConfig.result().isEmpty()) {
            throw new RuntimeException("Failed to get config data: " + encodedConfig);
        }

        return encodedConfig.result().get();
    }

    public void saveConfig(Path configDir) {
        Path configFile = configDir.resolve(CONFIG_PATH);

        DataResult<JsonElement> encodedConfig = CODEC.encode(this, JsonOps.INSTANCE, new JsonObject());
        if (encodedConfig.result().isEmpty()) {
            LoggingUtil.log(Level.WARN, "Failed to serialise JSON: {}", encodedConfig);
            return;
        }

        try {
            Files.createDirectories(configFile.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(configFile)) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(encodedConfig.result().get(), writer);
            }
        } catch (IOException e) {
            LoggingUtil.log(Level.ERROR, "Failed to write config file: ", e);
        }
    }
}
