package mod.icanttellyou.picturemode.mixin;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Tooltip.class)
public interface TooltipAccessor {
    //? if >=26.4 {
    /*@Accessor("messages")
    java.util.List<Component> getMessages();
    *///? } else {
    @Accessor("message")
    Component getMessage();
    //? }
}
