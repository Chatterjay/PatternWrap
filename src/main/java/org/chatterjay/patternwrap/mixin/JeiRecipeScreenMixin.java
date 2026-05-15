package org.chatterjay.patternwrap.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "mezz.jei.gui.recipes.RecipesGui", remap = false)
public class JeiRecipeScreenMixin {

    @Shadow(remap = false)
    private Screen parentScreen;

    @Unique
    private static final int BTN_SIZE = 14;

    @Inject(method = "render", at = @At("RETURN"))
    private void patternwrap$onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!(parentScreen instanceof appeng.client.gui.me.items.PatternEncodingTermScreen)) return;

        boolean active = WrapAsBookHandler.isActive();
        int w = ((Screen) (Object) this).width;
        int guiLeft = (w - 198) / 2;
        int btnX = guiLeft + 198 + 2;
        int btnY = 50;
        int s = BTN_SIZE;

        Font font = Minecraft.getInstance().font;
        String labelKey = active ? "patternwrap.button.wrap_on" : "patternwrap.button.wrap_off";
        String label = Component.translatable(labelKey).getString();
        int textX = btnX + (s - font.width(label)) / 2;
        int textY = btnY + (s - font.lineHeight) / 2;
        guiGraphics.drawString(font, label, textX, textY, active ? 0xFFFFAA : 0xAAAAAA, true);

        // Tooltip on hover
        if (mouseX >= btnX && mouseX < btnX + s && mouseY >= btnY && mouseY < btnY + s) {
            String tooltipKey = active ? "patternwrap.tooltip.wrap_as_book.on" : "patternwrap.tooltip.wrap_as_book.off";
            guiGraphics.renderTooltip(font, Component.translatable(tooltipKey), mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void patternwrap$onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!(parentScreen instanceof appeng.client.gui.me.items.PatternEncodingTermScreen)) return;
        if (button != 0) return;

        int w = ((Screen) (Object) this).width;
        int guiLeft = (w - 198) / 2;
        int btnX = guiLeft + 198 + 2;
        int btnY = 50;
        int s = BTN_SIZE;

        if (mouseX >= btnX && mouseX < btnX + s && mouseY >= btnY && mouseY < btnY + s) {
            WrapAsBookHandler.toggle();
            cir.setReturnValue(true);
        }
    }
}
