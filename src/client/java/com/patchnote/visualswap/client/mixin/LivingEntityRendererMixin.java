package com.patchnote.visualswap.client.mixin;

import com.patchnote.visualswap.client.combat.DamageWindowTracker;
import com.patchnote.visualswap.client.config.ModConfig;
import com.patchnote.visualswap.client.render.DamageWindowRenderData;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/// Drives the vanilla red hurt overlay from the tracked damage window. While the feature is on, the binary vanilla hurt
/// flash is replaced by the tracked window; the alpha is written into the render state and fed back into the overlay U
/// coordinate, which makes the vanilla overlay fade on every layer that uses the shared overlay coords. Death red is
/// left alone.
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin
{
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void visualswap$feedHurtOverlayAlpha(LivingEntity entity, LivingEntityRenderState state,
                                                 float partialTicks, CallbackInfo ci)
    {
        if (state.deathTime > 0.0f)
        {
            state.setData(DamageWindowRenderData.ALPHA, 0.0f);
            return;
        }
        if (!ModConfig.get().iFrameRednessActive())
        {
            state.setData(DamageWindowRenderData.ALPHA, 0.0f);
            return;
        }

        float alpha = DamageWindowTracker.alpha(entity.getId(), entity.tickCount, partialTicks);
        state.setData(DamageWindowRenderData.ALPHA, alpha);
        state.hasRedOverlay = alpha > 0.001f;
    }

    @Inject(method = "getOverlayCoords", at = @At("RETURN"), cancellable = true)
    private static void visualswap$fadeOverlayCoords(LivingEntityRenderState state, float whiteOverlayProgress,
                                                     CallbackInfoReturnable<Integer> cir)
    {
        if (state.deathTime > 0.0f || !state.hasRedOverlay) return;
        Float alpha = state.getData(DamageWindowRenderData.ALPHA);
        if (alpha == null || alpha <= 0.0f) return;

        // The red gradient occupies x 0..10 only (sampled through U 15..5). Map alpha 1..0 onto U 15..5 so the
        // sampled texel alpha equals the curve alpha and reaches exactly zero before the window ends.
        float fadeProgress = Math.clamp(1.0f / 3.0f + (2.0f / 3.0f) * alpha, 0.0f, 1.0f);
        cir.setReturnValue(OverlayTexture.pack(OverlayTexture.u(fadeProgress), OverlayTexture.v(true)));
    }
}
