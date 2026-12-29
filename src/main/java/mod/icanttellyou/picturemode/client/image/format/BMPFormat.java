package mod.icanttellyou.picturemode.client.image.format;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import mod.icanttellyou.picturemode.client.image.ImageWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageWrite;

import java.io.IOException;
import java.nio.channels.WritableByteChannel;

public class BMPFormat implements NativeImageFormat {
    public static final BMPFormat INSTANCE = new BMPFormat();
    public static final MapCodec<BMPFormat> CODEC = MapCodec.unit(INSTANCE);

    /**
     * Gets the name of the format
     *
     * @return The format name
     */
    @Override
    public String getFormatName() {
        return "bmp";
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
            int write = STBImageWrite.nstbi_write_bmp_to_func(
                writeCallback.address(),
                0L,
                image.getWidth(),
                this.getProperHeight(image),
                image.format().components(),
                //? if >=1.21.5 {
                image.getPointer()
                //? } else {
                //((mod.icanttellyou.picturemode.mixin.NativeImageAccessor) (Object) image).getPixels()
                //? }
            );

            writeCallback.throwIfException();
            if (write == 0)
                throw new IOException("Failed to write image: " + STBImage.stbi_failure_reason());
        }
    }

    @Override
    public MapCodec<? extends NativeImageFormat> codec() {
        return CODEC;
    }
}
