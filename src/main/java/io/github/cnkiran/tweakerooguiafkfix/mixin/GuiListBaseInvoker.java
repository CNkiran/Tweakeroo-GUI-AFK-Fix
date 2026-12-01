package io.github.cnkiran.tweakerooguiafkfix.mixin;

import fi.dy.masa.malilib.gui.GuiListBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiListBase.class)
public interface GuiListBaseInvoker
{
    @Invoker("reCreateListWidget")
    void afkFix$reCreateListWidget();
}
