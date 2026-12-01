package io.github.cnkiran.tweakerooguiafkfix.mixin;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(GuiBase.class)
public interface GuiBaseAccessor
{
    @Accessor("buttons")
    List<ButtonBase> afkFix$getButtons();
}
