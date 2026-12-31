package com.patchnote.visualswap.client.hud;

import com.patchnote.visualswap.client.combat.CombatClock;
import com.patchnote.visualswap.client.combat.CombatStamps;
import com.patchnote.visualswap.client.config.ModConfig;
import com.patchnote.visualswap.client.particles.SwapHitMasks;
import com.patchnote.visualswap.client.tracker.ClickTickTracker;
import com.patchnote.visualswap.client.utils.HotbarGeometry;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/// Draws the real vanilla hotbar-selection sprite around a locked-out slot, tinted and fading. Called before the
/// vanilla selection blit so the active slot's white frame stays on top where the 24px sprites overlap.
public final class TickLockoutHighlight
{
    public static final TickLockoutHighlight INSTANCE = new TickLockoutHighlight();

    private TickLockoutHighlight() { }

    public void drawBeforeSelection(GuiGraphicsExtractor graphics)
    {
        if (!ModConfig.get().hudActive() || !ModConfig.get().tickLockoutActive()) return;
        int tick = ClickTickTracker.getCurrentState().tick();
        if (!CombatStamps.INSTANCE.lockoutActive(tick)) return;

        float partial = CombatClock.INSTANCE.currentTickWithPartial() - tick;
        float alpha = CombatStamps.INSTANCE.lockoutAlpha(tick, partial);
        if (alpha <= 0.0f) return;

        int rgb = ModConfig.get().preset.isVanilla()
                  ? 0xFFFFFF
                  : (SwapHitMasks.tickLock().color() & 0xFFFFFF);
        int color = (Math.clamp(Math.round(alpha * 255.0f), 0, 255) << 24) | rgb;
        HotbarGeometry.blitSelectionFrame(graphics, CombatStamps.INSTANCE.lockoutSlot(), color);
    }
}
