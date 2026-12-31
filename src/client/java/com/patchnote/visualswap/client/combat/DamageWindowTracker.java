package com.patchnote.visualswap.client.combat;

import com.patchnote.visualswap.client.config.ModConfig;
import com.patchnote.visualswap.client.config.models.FadeCurve;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/// Tracks the estimated 10-tick damage window for each living entity. A window starts once when the observed hurt
/// timer rises and is never extended by a stronger hit inside the window (the difference-only rule). Timing uses the
/// entity's own tickCount so it stays aligned with the entity being rendered.
public final class DamageWindowTracker
{
    public static final int WINDOW_TICKS = 10;

    private static final Map<Integer, Integer> START_TICKS = new HashMap<>();
    private static final Map<Integer, Integer> LAST_HURT_TIME = new HashMap<>();
    private static final Set<Integer> SEEN = new HashSet<>();

    private DamageWindowTracker() { }

    public static void beginTick() { SEEN.clear(); }

    public static void observe(LivingEntity entity)
    {
        int id = entity.getId();
        SEEN.add(id);
        int now = entity.tickCount;

        Integer start = START_TICKS.get(id);
        if (start != null && now - start >= WINDOW_TICKS)
        {
            START_TICKS.remove(id);
            start = null;
        }

        int hurt = entity.hurtTime;
        int last = LAST_HURT_TIME.getOrDefault(id, 0);
        LAST_HURT_TIME.put(id, hurt);
        if (hurt > last && start == null)
        {
            START_TICKS.put(id, now);
        }
    }

    public static void endTick()
    {
        LAST_HURT_TIME.keySet().retainAll(SEEN);
        for (Iterator<Map.Entry<Integer, Integer>> it = START_TICKS.entrySet().iterator(); it.hasNext(); )
        {
            Map.Entry<Integer, Integer> entry = it.next();
            if (!SEEN.contains(entry.getKey())) it.remove();
        }
    }

    public static boolean hasWindow(int entityId)
    {
        return START_TICKS.containsKey(entityId);
    }

    public static float alpha(int entityId, int entityTickCount, float partialTicks)
    {
        Integer start = START_TICKS.get(entityId);
        if (start == null) return 0.0f;
        float elapsed = entityTickCount + partialTicks - start;
        float u = Math.clamp(elapsed / WINDOW_TICKS, 0.0f, 1.0f);
        if (u >= 1.0f) return 0.0f;
        FadeCurve curve = ModConfig.get().damageWindowFadeCurve;
        if (curve == null) curve = FadeCurve.EASE_OUT;
        return Math.clamp(curve.alpha(u), 0.0f, 1.0f);
    }

    public static void clear()
    {
        START_TICKS.clear();
        LAST_HURT_TIME.clear();
        SEEN.clear();
    }
}
