package io.github.cnkiran.tweakerooguiafkfix;

import io.github.cnkiran.tweakerooguiafkfix.mixin.MinecraftCooldownAccess;
import io.github.cnkiran.tweakerooguiafkfix.mixin.MinecraftInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

public final class AfkFixHandler
{
    private static int attackCounter;
    private static int useCounter;
    private static boolean attackHoldActive;
    private static boolean useHoldActive;
    private static int attackHoldTicks;
    private static int useHoldTicks;

    // True while we are actively simulating in a GUI. Used to release on transition out.
    private static boolean active;

    // Once a fatal error occurs, stop trying.
    private static boolean failed;

    private AfkFixHandler()
    {
    }

    public static void onClientTick(Minecraft mc)
    {
        if (failed)
        {
            return;
        }

        try
        {
            tick(mc);
        }
        catch (Throwable t)
        {
            failed = true;
            TweakerooAfkFix.LOGGER.error("[{}] Disabling itself after an unexpected error.",
                    TweakerooAfkFix.MOD_ID, t);
        }
    }

    private static void tick(Minecraft mc)
    {
        MinecraftInvoker inv = (MinecraftInvoker) mc;
        MinecraftCooldownAccess acc = (MinecraftCooldownAccess) mc;

        boolean enabled = AfkFixConfigs.ENABLED.getBooleanValue();
        boolean skipTyping = AfkFixConfigs.SKIP_TYPING_SCREENS.getBooleanValue();

        boolean canRun = enabled
                && mc.player != null
                && mc.level != null
                && mc.gameMode != null
                && mc.gui.screen() != null;

        if (canRun && skipTyping && isTyping(mc.gui.screen()))
        {
            canRun = false;
        }

        if (canRun == false)
        {
            if (active)
            {
                active = false;
                stopHolds(mc, inv);
            }

            resetCounters();
            return;
        }

        active = true;

        // Vanilla stamps missTime to 10000 on every tick while a screen is open (Minecraft#tick),
        // which would block startAttack(). Clear that stamp so attacks can actually run.
        if (acc.patcherGetMissTime() >= 10000)
        {
            acc.patcherSetMissTime(0);
        }

        tickAttack(mc, inv);
        tickUse(mc, inv);
    }

    private static void tickAttack(Minecraft mc, MinecraftInvoker inv)
    {
        boolean periodic = AfkFixConfigs.PERIODIC_ATTACK.getBooleanValue();
        boolean hold = AfkFixConfigs.HOLD_ATTACK.getBooleanValue();

        if (periodic && TweakerooCompat.isToggleEnabled("TWEAK_PERIODIC_HOLD_ATTACK"))
        {
            int interval = TweakerooCompat.getInt("PERIODIC_HOLD_ATTACK_INTERVAL", 20);
            int duration = TweakerooCompat.getInt("PERIODIC_HOLD_ATTACK_DURATION", 20);

            if (attackHoldActive)
            {
                inv.patcherContinueAttack(true);

                if (++attackHoldTicks >= duration)
                {
                    endAttackHold(inv);
                }
            }
            else if (++attackCounter >= interval)
            {
                attackHoldActive = true;
                attackHoldTicks = 0;
                attackCounter = 0;
                inv.patcherStartAttack();
            }
        }
        else if (periodic && TweakerooCompat.isToggleEnabled("TWEAK_PERIODIC_ATTACK"))
        {
            int interval = TweakerooCompat.getInt("PERIODIC_ATTACK_INTERVAL", 20);

            if (++attackCounter >= interval)
            {
                attackCounter = 0;
                inv.patcherStartAttack();
            }
        }
        else if (hold && TweakerooCompat.isToggleEnabled("TWEAK_HOLD_ATTACK"))
        {
            if (attackHoldActive == false)
            {
                attackHoldActive = true;
                inv.patcherStartAttack();
            }

            inv.patcherContinueAttack(true);
        }
        else
        {
            endAttackHold(inv);
        }
    }

    private static void endAttackHold(MinecraftInvoker inv)
    {
        if (attackHoldActive)
        {
            attackHoldActive = false;
            attackHoldTicks = 0;
            attackCounter = 0;
            inv.patcherContinueAttack(false);
        }
    }

    private static void tickUse(Minecraft mc, MinecraftInvoker inv)
    {
        boolean periodic = AfkFixConfigs.PERIODIC_USE.getBooleanValue();
        boolean hold = AfkFixConfigs.HOLD_USE.getBooleanValue();

        if (periodic && TweakerooCompat.isToggleEnabled("TWEAK_PERIODIC_HOLD_USE"))
        {
            int interval = TweakerooCompat.getInt("PERIODIC_HOLD_USE_INTERVAL", 20);
            int duration = TweakerooCompat.getInt("PERIODIC_HOLD_USE_DURATION", 20);

            if (useHoldActive)
            {
                tryStartUse(mc, inv);

                if (++useHoldTicks >= duration)
                {
                    endUseHold(mc, inv);
                }
            }
            else if (++useCounter >= interval)
            {
                useHoldActive = true;
                useHoldTicks = 0;
                useCounter = 0;
                tryStartUse(mc, inv);
            }
        }
        else if (periodic && TweakerooCompat.isToggleEnabled("TWEAK_PERIODIC_USE"))
        {
            int interval = TweakerooCompat.getInt("PERIODIC_USE_INTERVAL", 20);

            if (++useCounter >= interval)
            {
                useCounter = 0;
                inv.patcherStartUseItem();
            }
        }
        else if (hold && TweakerooCompat.isToggleEnabled("TWEAK_HOLD_USE"))
        {
            useHoldActive = true;
            tryStartUse(mc, inv);
        }
        else
        {
            endUseHold(mc, inv);
        }
    }

    private static void tryStartUse(Minecraft mc, MinecraftInvoker inv)
    {
        MinecraftCooldownAccess acc = (MinecraftCooldownAccess) mc;

        // Match vanilla's continuous use gating (Minecraft#handleKeybinds).
        if (acc.patcherGetRightClickDelay() == 0 && mc.player.isUsingItem() == false)
        {
            inv.patcherStartUseItem();
        }
    }

    private static void endUseHold(Minecraft mc, MinecraftInvoker inv)
    {
        if (useHoldActive)
        {
            useHoldActive = false;
            useHoldTicks = 0;
            useCounter = 0;

            if (mc.player != null && mc.player.isUsingItem())
            {
                mc.gameMode.releaseUsingItem(mc.player);
            }
        }
    }

    private static void stopHolds(Minecraft mc, MinecraftInvoker inv)
    {
        if (attackHoldActive && mc.player != null)
        {
            inv.patcherContinueAttack(false);
        }

        attackHoldActive = false;
        attackHoldTicks = 0;

        if (useHoldActive && mc.player != null && mc.player.isUsingItem() && mc.gameMode != null)
        {
            mc.gameMode.releaseUsingItem(mc.player);
        }

        useHoldActive = false;
        useHoldTicks = 0;
    }

    private static void resetCounters()
    {
        attackCounter = 0;
        useCounter = 0;
    }

    private static boolean isTyping(Screen screen)
    {
        return screen.getFocused() instanceof EditBox;
    }
}
