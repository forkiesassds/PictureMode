package mod.icanttellyou.picturemode.client.image.format;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import mod.icanttellyou.picturemode.client.config.*;
import mod.icanttellyou.picturemode.client.config.binding.DataBinding;
import mod.icanttellyou.picturemode.client.config.binding.DataBindingFactory;
import mod.icanttellyou.picturemode.client.image.ImageWriteCallback;
import mod.icanttellyou.picturemode.util.CodecUtil;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageWrite;

import java.io.IOException;
import java.nio.channels.WritableByteChannel;

public record JPGFormat(int quality) implements NativeImageFormat, AbstractGUIOptionsProviderFactory {
    public static final MapCodec<JPGFormat> CODEC = CodecUtil.populateIfAbsent(Codec.intRange(1, 100).optionalFieldOf("quality"), 75)
        .xmap(JPGFormat::new, format -> format.quality);

    public JPGFormat() {
        this(75);
    }

    /**
     * Gets the name of the format
     *
     * @return The format name
     */
    @Override
    public String getFormatName() {
        return "jpg";
    }

    /**
     * Writes the image to a buffer
     *
     * @param image   The image to write
     * @param channel The buffer to write into.
     */
    @Override
    public void write(NativeImage image, WritableByteChannel channel) throws IOException {
        try (ImageWriteCallback writeCallback = new ImageWriteCallback(channel)) {
            int write = STBImageWrite.nstbi_write_jpg_to_func(
                writeCallback.address(),
                0L,
                image.getWidth(),
                this.getProperHeight(image),
                image.format().components(),
                //? if >=1.21.5 {
                image.getPointer(),
                //? } else {
                //((mod.icanttellyou.picturemode.mixin.NativeImageAccessor) (Object) image).getPixels(),
                //? }
                this.quality
            );

            writeCallback.throwIfException();
            if (write == 0)
                throw new IOException("Failed to write image: " + STBImage.stbi_failure_reason());
        }
    }

    /**
     * Gets the codec for format's config provider
     *
     * @return The format's config provider codec
     */
    @Override
    public MapCodec<? extends NativeImageFormat> codec() {
        return CODEC;
    }

    @Override
    public GUIOptionsProvider getGUIOptionsProvider() {
        return new GUIOptionsProvider() {
            @Override
            public void provide(
                DataBindingFactory<Object> bindingFactory,
                YetAnotherConfigLib.Builder builder,
                ConfigCategory.Builder mainCategory
            ) {
                DataBinding<Object> quality = bindingFactory.key("quality");

                mainCategory.group(OptionGroup.createBuilder()
                    .name(ConfigHelper.getConfigText("format.jpg.settings"))
                    .option(Option.<Integer>createBuilder()
                        .name(ConfigHelper.getConfigText("format.jpg.quality.name"))
                        .description(OptionDescription.of(ConfigHelper.getConfigText("format.jpg.quality.desc")))
                        .binding(75, quality::getValue, quality::setValue)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                            .range(1, 100)
                            .step(1))
                        .build())
                    .build());
            }
        };
    }
}
