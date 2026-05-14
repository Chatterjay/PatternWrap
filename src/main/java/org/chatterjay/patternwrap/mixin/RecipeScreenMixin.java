package org.chatterjay.patternwrap.mixin;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.emi.emi.screen.RecipeScreen", remap = false)
public class RecipeScreenMixin {

    @Shadow(remap = false)
    public AbstractContainerScreen<?> old;

    @Shadow(remap = false)
    private int x, y, backgroundWidth;

    @Unique
    private static final int BTN_SIZE = 18;

    @Inject(method = "render", at = @At("RETURN"))
    private void patternwrap$onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!(old instanceof PatternEncodingTermScreen)) return;

        boolean active = WrapAsBookHandler.isActive();
        int btnX = x + backgroundWidth - BTN_SIZE - 2;
        int btnY = y + 5;
        int s = BTN_SIZE;

        guiGraphics.fill(btnX, btnY, btnX + s, btnY + s, active ? 0xFF555555 : 0xFF333333);
        if (active) {
            guiGraphics.fill(btnX + 1, btnY + 1, btnX + s - 1, btnY + s - 1, 0x40FFFF00);
        }

        guiGraphics.fill(btnX, btnY, btnX + s, btnY + 1, 0xFF888888);
        guiGraphics.fill(btnX, btnY + s - 1, btnX + s, btnY + s, 0xFF888888);
        guiGraphics.fill(btnX, btnY, btnX + 1, btnY + s, 0xFF888888);
        guiGraphics.fill(btnX + s - 1, btnY, btnX + s, btnY + s, 0xFF888888);

        Font font = Minecraft.getInstance().font;
        String label = active ? "书" : "WB";
        int textX = btnX + (s - font.width(label)) / 2;
        int textY = btnY + (s - font.lineHeight) / 2;
        guiGraphics.drawString(font, label, textX, textY, 0xFFFFFF, true);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void patternwrap$onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!(old instanceof PatternEncodingTermScreen)) return;
        if (button != 0) return;

        int btnX = x + backgroundWidth - BTN_SIZE - 2;
        int btnY = y + 5;
        int s = BTN_SIZE;

        if (mouseX >= btnX && mouseX < btnX + s && mouseY >= btnY && mouseY < btnY + s) {
            WrapAsBookHandler.toggle();
            cir.setReturnValue(true);
        }
    }
}
