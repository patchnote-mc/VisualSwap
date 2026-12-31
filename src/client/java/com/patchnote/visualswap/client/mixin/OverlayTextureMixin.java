package com.patchnote.visualswap.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/// Replaces the shared 16x16 entity overlay texture with one whose red-overlay rows fade horizontally (U 0 = vanilla
/// full red, U 15 = transparent). The per-entity fade then rides on the normal overlay U coordinate, so every layer
/// that uses {@code LivingEntityRenderer.getOverlayCoords(state, ...)} fades together.
@Mixin(OverlayTexture.class)
public class OverlayTextureMixin
{
    private static final int RED_ALPHA = 0xB2;

    @Mutable
    @Shadow
    private GpuTextureView textureView;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void visualswap$installFadeOverlayTexture(CallbackInfo ci)
    {
        GpuDevice device = RenderSystem.getDevice();
        GpuTexture texture = device.createTexture(() -> "Visual Swap Fade Overlay", 5, GpuFormat.RGBA8_UNORM, 16, 16, 1, 1);
        try (NativeImage pixels = new NativeImage(16, 16, false))
        {
            for (int y = 0; y < 16; y++)
            {
                for (int x = 0; x < 16; x++)
                {
                    if (y < 8)
                    {
                        // The fade only uses U 5..15 (x 10..0 in sampled texel space), so the gradient must reach zero
                        // by x = 10. Columns 11..15 stay transparent — that removes the residual ~30% red floor that
                        // otherwise pops out when hasRedOverlay turns off at the end of the window.
                        float fade = Math.clamp((10.0f - (float) x) / 10.0f, 0.0f, 1.0f);
                        int alpha = Math.round(RED_ALPHA * fade);
                        pixels.setPixel(x, y, ARGB.color(alpha, 255, 0, 0));
                    }
                    else
                    {
                        // Keep vanilla's white overlay gradient intact.
                        int alpha = (int) ((1.0f - (float) x / 15.0f * 0.75f) * 255.0f);
                        pixels.setPixel(x, y, ARGB.white(alpha));
                    }
                }
            }
            pixels.writeToGpuTexture(device.createCommandEncoder(), texture);
        }

        GpuTextureView fadeView = device.createTextureView(texture);
        texture.close();
        if (this.textureView != null) this.textureView.close();
        this.textureView = fadeView;
    }
}
