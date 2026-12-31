package com.patchnote.visualswap.client.combat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

/// Tick-driven HUD stamps for the combat visualizations. Kept Minecraft-free so the timing matches the swap-window
/// style and can be tested without a client.
public final class CombatStamps
{
    public static final CombatStamps INSTANCE = new CombatStamps();

    public enum Glyph
    {
        KB("kb_displaced"),
        SPRINT_EXTRA("sprint_extra"),
        SPRINT_NONE("sprint_none"),
        LOCK("tick_lock");

        private final String mask;

        Glyph(String mask) { this.mask = mask; }

        public String mask() { return this.mask; }
    }

    public record Stamp(Glyph glyph, boolean mirror, int untilTick) { }

    private record Live(Glyph glyph, boolean mirror, int untilTick) { }

    private final EnumMap<Glyph, Live> live = new EnumMap<>(Glyph.class);

    private int lockSlot = -1;
    private int lockStartTick;
    private int lockUntilTick;

    private CombatStamps() { }

    public void show(Glyph glyph, boolean mirror, int tick, int duration)
    {
        int until = tick + Math.max(1, duration);
        this.live.put(glyph, new Live(glyph, mirror, until));
    }

    public void showSprint(boolean extra, int tick, int duration)
    {
        this.live.remove(Glyph.SPRINT_EXTRA);
        this.live.remove(Glyph.SPRINT_NONE);
        show(extra ? Glyph.SPRINT_EXTRA : Glyph.SPRINT_NONE, false, tick, duration);
    }

    public void showLockout(int slot, int tick, int duration)
    {
        this.lockSlot = slot;
        this.lockStartTick = tick;
        this.lockUntilTick = tick + Math.max(1, duration);
        show(Glyph.LOCK, false, tick, duration);
    }

    public List<Stamp> active(int tick)
    {
        List<Stamp> result = new ArrayList<>(4);
        for (Glyph glyph : Glyph.values())
        {
            Live entry = this.live.get(glyph);
            if (entry != null && tick < entry.untilTick())
            {
                result.add(new Stamp(entry.glyph(), entry.mirror(), entry.untilTick()));
            }
            else if (entry != null)
            {
                this.live.remove(glyph);
            }
        }
        return result;
    }

    public boolean lockoutActive(int tick) { return this.lockSlot >= 0 && tick < this.lockUntilTick; }

    public int lockoutSlot() { return this.lockSlot; }

    /// 1 at the lockout tick, fading linearly to 0 at expiry.
    public float lockoutAlpha(int tick, float partialTicks)
    {
        if (!lockoutActive(tick)) return 0.0f;
        float elapsed = (tick - this.lockStartTick) + partialTicks;
        float span = Math.max(1, this.lockUntilTick - this.lockStartTick);
        return Math.clamp(1.0f - elapsed / span, 0.0f, 1.0f);
    }

    public void clear()
    {
        this.live.clear();
        this.lockSlot = -1;
        this.lockStartTick = 0;
        this.lockUntilTick = 0;
    }
}
