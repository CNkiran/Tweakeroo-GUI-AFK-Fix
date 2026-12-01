package io.github.cnkiran.tweakerooguiafkfix.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftCooldownAccess
{
    @Accessor("missTime")
    int patcherGetMissTime();

    @Accessor("missTime")
    void patcherSetMissTime(int value);

    @Accessor("rightClickDelay")
    int patcherGetRightClickDelay();
}
