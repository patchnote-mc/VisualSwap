package com.patchnote.visualswap.client.hud;

import com.patchnote.visualswap.client.combat.CombatStamps;
import com.patchnote.visualswap.client.config.ModConfig;
import com.patchnote.visualswap.client.particles.SwapHitMasks;
import com.patchnote.visualswap.client.tracker.ClickTickTracker;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/// Second HUD row under the swap glyph: knockback-displacement, sprint-reset and tick-lockout stamps. Same 7x7 pixel
/// language as {@link SwapHitGlyph}; Vanilla preset draws them inverted white, Practice/Custom use glyph colours.
public final class CombatStampGlyph implements HudElement
{
    private static final int SCALE = 1;
    private static final int VERTICAL_OFFSET = 33;
    private static final int GAP = 5;

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics)
    {
        if (!ModConfig.get().hudActive()) return;

        int tick = ClickTickTracker.getCurrentState().tick();
        List<CombatStamps.Stamp> stamps = CombatStamps.INSTANCE.active(tick);
        if (stamps.isEmpty()) return;

        List<SwapHitMasks.Mask> masks = new ArrayList<>(stamps.size());
        int totalWidth = 0;
        for (CombatStamps.Stamp stamp : stamps)
        {
            SwapHitMasks.Mask mask = maskFor(stamp.glyph());
            if (mask == null || !mask.canDraw()) continue;
            masks.add(mask);
            totalWidth += mask.width() * SCALE;
        }
        if (masks.isEmpty()) return;
        totalWidth += GAP * (masks.size() - 1);

        int left = (graphics.guiWidth() - totalWidth) / 2;
        int top = graphics.guiHeight() / 2 + VERTICAL_OFFSET;
        boolean vanilla = ModConfig.get().preset.isVanilla();

        for (int i = 0; i < stamps.size(); i++)
        {
            CombatStamps.Stamp stamp = stamps.get(i);
            SwapHitMasks.Mask mask = masks.get(i);
            int color = mask.color();
            for (int row = 0; row < mask.height(); row++)
            {
                for (int col = 0; col < mask.width(); col++)
                {
                    int sourceCol = stamp.mirror() ? mask.width() - 1 - col : col;
                    if (!mask.filled(sourceCol, row)) continue;
                    int x = left + col * SCALE;
                    int y = top + row * SCALE;
                    graphics.fill(
                            vanilla ? GuiPipeline.INVERT : GuiPipeline.DEFAULT,
                            x, y, x + SCALE, y + SCALE, color
                    );
                }
            }
            left += mask.width() * SCALE + GAP;
        }
    }

    private static SwapHitMasks.Mask maskFor(CombatStamps.Glyph glyph)
    {
        return switch (glyph)
        {
            case KB -> SwapHitMasks.kbDisplaced();
            case SPRINT_EXTRA -> SwapHitMasks.sprintExtra();
            case SPRINT_NONE -> SwapHitMasks.sprintNone();
            case LOCK -> SwapHitMasks.tickLock();
        };
    }
}
