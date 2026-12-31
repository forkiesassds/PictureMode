//? if >=1.21 {
package mod.icanttellyou.picturemode.mixin;

import mod.icanttellyou.picturemode.imixin.PMUnpausedPartialTicks;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(DeltaTracker.Timer.class)
public class DeltaTrackerTimerMixin implements PMUnpausedPartialTicks {
    @Shadow private float deltaTickResidual;

    @Override
    public float pm$getUnpausedPartialTicks() {
        return this.deltaTickResidual;
    }
}
//? }