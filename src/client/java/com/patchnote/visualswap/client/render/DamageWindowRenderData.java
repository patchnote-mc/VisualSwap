package com.patchnote.visualswap.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/// Per-frame alpha handed from {@code LivingEntityRendererMixin} to {@link DamageWindowOverlayLayer}. A render-state
/// data key is needed because the generic living render state does not carry an entity id.
public final class DamageWindowRenderData
{
    public static final RenderStateDataKey<Float> ALPHA =
            RenderStateDataKey.create(() -> "visualswap_damage_window_alpha");

    private DamageWindowRenderData() { }
}
