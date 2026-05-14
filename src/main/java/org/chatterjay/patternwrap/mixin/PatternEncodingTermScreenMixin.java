package org.chatterjay.patternwrap.mixin;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PatternEncodingTermScreen.class, remap = false)
public class PatternEncodingTermScreenMixin {

    @Shadow(remap = false)
    private Font font;

    @Unique
    private static final int BTN_SIZE = 18;

    @Unique
    private int patternwrap$btnX, patternwrap$btnY;

    @Unique
    private void patternwrap$initButtonPos() {
        var self = (PatternEncodingTermScreen<?>) (Object) this;
        patternwrap$btnX = self.getGuiLeft() + self.getXSize() - BTN_SIZE - 8;
        patternwrap$btnY = self.getGuiTop() + 6;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void patternwrap$onInit(CallbackInfo ci) {
        patternwrap$initButtonPos();
    }

    @Inject(method = "updateBeforeRender", at = @At("HEAD"))
    private void patternwrap$updatePos(CallbackInfo ci) {
        if (patternwrap$btnX == 0) patternwrap$initButtonPos();
    }

    @Inject(method = "drawFG", at = @At("RETURN"))
    private void patternwrap$renderButton(GuiGraphics guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        boolean active = WrapAsBookHandler.isActive();
        int x = patternwrap$btnX, y = patternwrap$btnY, s = BTN_SIZE;

        // Background
        guiGraphics.fill(x, y, x + s, y + s, active ? 0xFF555555 : 0xFF333333);
        if (active) {
            guiGraphics.fill(x + 1, y + 1, x + s - 1, y + s - 1, 0x40FFFF00);
        }

        // Border
        guiGraphics.fill(x, y, x + s, y + 1, 0xFF888888);
        guiGraphics.fill(x, y + s - 1, x + s, y + s, 0xFF888888);
        guiGraphics.fill(x, y, x + 1, y + s, 0xFF888888);
        guiGraphics.fill(x + s - 1, y, x + s, y + s, 0xFF888888);

        // Text
        String label = active ? "书" : "WB";
        int textX = x + (s - font.width(label)) / 2;
        int textY = y + (s - font.lineHeight) / 2;
        guiGraphics.drawString(font, label, textX, textY, 0xFFFFFF, true);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void patternwrap$onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0) {
            int x = patternwrap$btnX, y = patternwrap$btnY, s = BTN_SIZE;
            if (mouseX >= x && mouseX < x + s && mouseY >= y && mouseY < y + s) {
                WrapAsBookHandler.toggle();
                cir.setReturnValue(true);
            }
        }
    }
}
