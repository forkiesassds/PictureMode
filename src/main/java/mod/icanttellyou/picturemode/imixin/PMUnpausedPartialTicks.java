//? if >=1.21 {
package mod.icanttellyou.picturemode.imixin;

/**
 * A mixin helper for getting game partial ticks even when paused.
 */
public interface PMUnpausedPartialTicks {
    /**
     * Gets the current partial ticks, even when the game is paused
     *
     * @return The current partial ticks.
     */
    float pm$getUnpausedPartialTicks();
}
//? }