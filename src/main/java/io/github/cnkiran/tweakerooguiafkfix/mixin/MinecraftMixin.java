package io.github.cnkiran.tweakerooguiafkfix.mixin;

import io.github.cnkiran.tweakerooguiafkfix.AfkFixHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin
{
    @Inject(method = "tick", at = @At("TAIL"))
    private void afkFix$afterTick(CallbackInfo ci)
    {
        AfkFixHandler.onClientTick((Minecraft) (Object) this);
    }
}
