package com.patchnote.visualswap.client.mixin;

import com.patchnote.visualswap.client.hud.TickLockoutHighlight;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/// Draws the locked-out slot's ghost selection frame just before the vanilla selection sprite, so the real selected
/// slot's frame remains on top.
@Mixin(Hud.class)
public class HudSelectionFrameMixin
{
    @Inject(
            method = "extractItemHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 1
            )
    )
    private void visualswap$ghostSelectionFrame(GuiGraphicsExtractor graphics, CallbackInfo ci)
    {
        TickLockoutHighlight.INSTANCE.drawBeforeSelection(graphics);
    }
}
