package mod.icanttellyou.picturemode.client.image.format;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import mod.icanttellyou.picturemode.client.config.AbstractGUIOptionsProviderFactory;
import mod.icanttellyou.picturemode.util.LoggingUtil;
import org.slf4j.event.Level;

import java.io.IOException;
import java.nio.channels.WritableByteChannel;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * An interface for a format for writing {@link NativeImage} objects
 */
public interface NativeImageFormat {
    /**
     * Gets the name of the format
     *
     * @return The format name
     */
    String getFormatName();

    /**
     * Checks if the image is valid for the given components
     *
     * @param components The image components to validate against
     * @return Whether the image is valid for the format
     */
    default boolean imageValidForFormat(NativeImage.Format components) {
        //? if >=26.3 {
        //return true;
        //? } else {
        return components.supportedByStb();
        //? }
    }

    /**
     * Writes the image to a buffer
     *
     * @param image   The image to write
     * @param channel The buffer to write into.
     */
    void write(NativeImage image, WritableByteChannel channel) throws IOException;

    /**
     * Gets proper height for image, based on format limitations.
     *
     * @param image The image to get proper height for
     * @return The proper height of the image.
     */
    default int getProperHeight(NativeImage image) {
        int height = Math.min(image.getHeight(), Integer.MAX_VALUE / image.getWidth() / image.format().components());
        if (height < image.getHeight()) {
            LoggingUtil.log(Level.WARN, "Dropping image height from {} to {} to fit the size into 32-bit signed int", image.getHeight(), height);
        }

        return height;
    }

    /**
     * Gets the codec for this format
     *
     * @return The {@link MapCodec} for this format
     */
    MapCodec<? extends NativeImageFormat> codec();
}
