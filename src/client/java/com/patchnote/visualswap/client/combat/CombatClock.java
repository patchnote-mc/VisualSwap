package com.patchnote.visualswap.client.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;

/// Current tick plus the frame's partial tick, for the damage-window alpha curve.
public final class CombatClock
{
    public static final CombatClock INSTANCE = new CombatClock();

    private int currentTick;

    private CombatClock() { }

    public void setCurrentTick(int tick) { this.currentTick = tick; }

    public int currentTick() { return this.currentTick; }

    public float currentTickWithPartial()
    {
        float partial = 0.0f;
        Minecraft client = Minecraft.getInstance();
        if (client != null)
        {
            DeltaTracker tracker = client.getDeltaTracker();
            if (tracker != null) partial = tracker.getGameTimeDeltaPartialTick(false);
        }
        return this.currentTick + partial;
    }
}
