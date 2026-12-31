package com.patchnote.visualswap.client.combat;

import com.patchnote.visualswap.client.config.ModConfig;
import com.patchnote.visualswap.client.particles.ParticlesHandler;
import com.patchnote.visualswap.client.tracker.ClickTickState;
import com.patchnote.visualswap.client.tracker.ClickTickTracker;
import com.patchnote.visualswap.client.tracker.HotbarRequestSignal;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;

/// Drives the combat visualizations: knockback displacement, sprint-reset stamp, tick lockout and the
/// damage-window tracker. Called once per client tick after {@code SwapHandler}.
public final class CombatHandler
{
    public static final CombatHandler INSTANCE = new CombatHandler();

    private static final float DISPLACEMENT_THRESHOLD_DEGREES = 30.0f;
    private static final int SPRINT_COMBO_WINDOW_TICKS = 20;

    private int lastAttackTick = -1;
    private boolean hasLastAttack;
    /// Yaw sampled at the end of the previous client tick — the rotation the server has when a same-tick flick-and-click
    /// attack is processed.
    private float previousYaw;
    private boolean hasPreviousYaw;

    private CombatHandler() { }

    /* EVENTS */

    public void eventTick(Minecraft client)
    {
        if (client.player == null || client.level == null)
        {
            reset();
            return;
        }

        ClickTickState state = ClickTickTracker.getCurrentState();
        int tick = state.tick();
        CombatClock.INSTANCE.setCurrentTick(tick);

        handleTickLockout(tick, state);
        observeDamageWindows(client);
        CombatStamps.INSTANCE.active(tick); // purge expired entries

        this.previousYaw = client.player.getYRot();
        this.hasPreviousYaw = true;
    }

    public void eventAttackEntity(Player player, Entity target)
    {
        Minecraft client = Minecraft.getInstance();
        if (player != client.player) return;
        if (!(target instanceof LivingEntity)) return;

        int tick = player.tickCount;
        int duration = ModConfig.get().flashVisibleTicks;

        float attackScale = player.getAttackStrengthScale(0.5f);
        boolean sprintExtra = player.isSprinting() && attackScale > 0.9f;
        int knockbackLevel = knockbackLevel(player.getMainHandItem());
        boolean extraKnockback = sprintExtra || knockbackLevel > 0;

        // Sprint stamp: only on a hit that follows another hit inside the combo window, so the first neutral hit stays quiet.
        if (ModConfig.get().hudActive() && ModConfig.get().sprintStampActive()
                && this.hasLastAttack
                && tick - this.lastAttackTick >= 0
                && tick - this.lastAttackTick <= SPRINT_COMBO_WINDOW_TICKS)
        {
            CombatStamps.INSTANCE.showSprint(sprintExtra, tick, duration);
        }

        if (ModConfig.get().knockbackDisplacementActive() && extraKnockback)
        {
            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float hitYaw = this.hasPreviousYaw ? this.previousYaw : player.getYRot();
            float delta = wrapDegrees(hitYaw - bearing);

            if (Math.abs(delta) >= DISPLACEMENT_THRESHOLD_DEGREES)
            {
                boolean mirror = delta < 0.0f;
                if (ModConfig.get().hudActive())
                {
                    CombatStamps.INSTANCE.show(CombatStamps.Glyph.KB, mirror, tick, duration);
                }
                if (ModConfig.get().particlesActive())
                {
                    double yaw = Math.toRadians(hitYaw);
                    double dirX = -Math.sin(yaw);
                    double dirZ = Math.cos(yaw);
                    float intensity = Math.clamp(
                            (Math.abs(delta) - DISPLACEMENT_THRESHOLD_DEGREES) / 60.0f, 0.0f, 1.0f);
                    ParticlesHandler.spawnDisplacement(client, target, dirX, dirZ, intensity);
                }
            }
        }

        this.lastAttackTick = tick;
        this.hasLastAttack = true;
    }

    public void reset()
    {
        this.lastAttackTick = -1;
        this.hasLastAttack = false;
        this.hasPreviousYaw = false;
        HotbarRequestSignal.clear();
        CombatStamps.INSTANCE.clear();
        DamageWindowTracker.clear();
    }

    /* HELPERS */

    private void handleTickLockout(int tick, ClickTickState state)
    {
        List<Integer> requests = HotbarRequestSignal.consume();
        if (requests.size() < 2) return;
        if (!ModConfig.get().hudActive() || !ModConfig.get().tickLockoutActive()) return;

        int finalSlot = state.selectedSlot();
        int locked = -1;
        for (int slot : requests)
        {
            if (slot != finalSlot)
            {
                locked = slot;
                break;
            }
        }
        if (locked < 0) return;

        CombatStamps.INSTANCE.showLockout(locked, tick, ModConfig.get().flashVisibleTicks);
    }

    private void observeDamageWindows(Minecraft client)
    {
        if (!ModConfig.get().iFrameRednessActive())
        {
            DamageWindowTracker.clear();
            return;
        }

        DamageWindowTracker.beginTick();
        for (Entity entity : client.level.entitiesForRendering())
        {
            if (entity instanceof LivingEntity living) DamageWindowTracker.observe(living);
        }
        if (client.player != null) DamageWindowTracker.observe(client.player);
        DamageWindowTracker.endTick();
    }

    private static int knockbackLevel(ItemStack stack)
    {
        int level = 0;
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet())
        {
            if (entry.getKey().is(Enchantments.KNOCKBACK)) level = entry.getIntValue();
        }
        return level;
    }

    private static float wrapDegrees(float degrees)
    {
        float wrapped = degrees % 360.0f;
        if (wrapped >= 180.0f) wrapped -= 360.0f;
        if (wrapped < -180.0f) wrapped += 360.0f;
        return wrapped;
    }
}
