package io.github.cnkiran.tweakerooguiafkfix.mixin;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import io.github.cnkiran.tweakerooguiafkfix.AfkFixConfigGui;
import io.github.cnkiran.tweakerooguiafkfix.TweakerooCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Adds a dedicated tab button to Tweakeroo's config screen, in the same row as
 * "All / Generic / Fixes / Lists / Tweaks / ...".
 *
 * <p>Targeted by name so no compile-time dependency on Tweakeroo is needed.</p>
 */
@Mixin(targets = "fi.dy.masa.tweakeroo.gui.GuiConfigs")
public class GuiConfigsMixin
{
    @Unique
    private static boolean afkFix$selected;

    @Inject(method = "initGui", at = @At("TAIL"))
    private void afkFix$addTabButton(CallbackInfo ci)
    {
        GuiBase gui = (GuiBase) (Object) this;
        List<ButtonBase> buttons = ((GuiBaseAccessor) (Object) this).afkFix$getButtons();

        int x = 10;

        for (ButtonBase button : buttons)
        {
            if (button.getY() == 26)
            {
                x = Math.max(x, button.getX() + button.getWidth() + 2);
            }
        }

        ButtonGeneric tabButton = new ButtonGeneric(x, 26, -1, 20, "后台挂机修复");
        tabButton.setEnabled(!afkFix$selected);

        gui.addButton(tabButton, (button, mouseButton) ->
        {
            afkFix$selected = true;
            TweakerooCompat.setTweakerooConfigTabNull();
            ((GuiListBaseInvoker) (Object) this).afkFix$reCreateListWidget();
            gui.initGui();
        });
    }

    @Inject(method = "getConfigs", at = @At("HEAD"), cancellable = true)
    private void afkFix$getConfigs(CallbackInfoReturnable<List<ConfigOptionWrapper>> cir)
    {
        if (afkFix$selected)
        {
            // Once the user clicks one of Tweakeroo's own tabs, the static "tab"
            // field is no longer null, so we drop back to the normal content.
            if (TweakerooCompat.getTweakerooConfigTab() == null)
            {
                cir.setReturnValue(AfkFixConfigGui.buildConfigList());
                return;
            }

            afkFix$selected = false;
        }
    }
}
