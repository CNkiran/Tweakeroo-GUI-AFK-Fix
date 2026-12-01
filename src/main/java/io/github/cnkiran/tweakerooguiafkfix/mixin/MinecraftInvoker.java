package io.github.cnkiran.tweakerooguiafkfix.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftInvoker
{
    @Invoker("startAttack")
    boolean patcherStartAttack();

    @Invoker("startUseItem")
    void patcherStartUseItem();

    @Invoker("continueAttack")
    void patcherContinueAttack(boolean down);
}
