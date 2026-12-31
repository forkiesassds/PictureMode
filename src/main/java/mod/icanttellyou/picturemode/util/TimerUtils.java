package mod.icanttellyou.picturemode.util;

import net.minecraft.client.Minecraft;

public final class TimerUtils {
    private TimerUtils() {}

    public static float getDeltaTicks() {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=1.21 {
        return getUnpausedTicks(minecraft.getDeltaTracker());
        //? } else {
        //return minecraft.getFrameTime();
        //? }
    }

    //? if >=1.21 {
    public static float getUnpausedTicks(net.minecraft.client.DeltaTracker tracker) {
        if (tracker instanceof mod.icanttellyou.picturemode.imixin.PMUnpausedPartialTicks unpaused) {
            return unpaused.pm$getUnpausedPartialTicks();
        }

        return tracker.getGameTimeDeltaPartialTick(true);
    }
    //? }
}
