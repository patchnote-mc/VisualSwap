package com.patchnote.visualswap.client.hud.click;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.patchnote.visualswap.VisualSwap;
import com.patchnote.visualswap.client.utils.HotbarGeometry;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.resources.Identifier;

/// GUI pipeline that recolours a texture into a gamma-shaded tint silhouette (see {@code white_silhouette.fsh})
public final class ItemFlashPipeline
{
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath(
            VisualSwap.MOD_ID,
            "core/white_silhouette"
    );

    private static final RenderPipeline WHITE_SILHOUETTE_PIPELINE = //
            RenderPipeline.builder() //
                          .withLocation(Identifier.fromNamespaceAndPath(VisualSwap.MOD_ID, "pipeline/white_silhouette"))
                          .withVertexShader(SHADER)
                          .withFragmentShader(SHADER)
                          .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                          .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                          .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                          .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                          .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                          .withPrimitiveTopology(PrimitiveTopology.QUADS)
                          .build();

    public static final GuiPipeline WHITE_SILHOUETTE = GuiPipeline.of(() -> WHITE_SILHOUETTE_PIPELINE);

    private ItemFlashPipeline() { }

    /// A silhouette re-blit of an atlas-rendered GUI item: same texture view, pose, bounds and scissor as the item's
    /// own blit, drawn through {@link #WHITE_SILHOUETTE} with {@code tint} (packed via {@link ItemFlash#packTint}).
    public static BlitRenderState silhouetteBlit(GuiItemRenderState itemState, GuiItemAtlas.SlotView slotView, int tint)
    {
        return new BlitRenderState(
                WHITE_SILHOUETTE,
                TextureSetup.singleTexture(
                        slotView.textureView(), //
                        RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)
                ),
                itemState.pose(),
                itemState.x(),
                itemState.y(),
                itemState.x() + HotbarGeometry.SLOT_SIZE,
                itemState.y() + HotbarGeometry.SLOT_SIZE,
                slotView.u0(),
                slotView.u1(),
                slotView.v0(),
                slotView.v1(),
                tint,
                itemState.scissorArea(),
                null
        );
    }
}
