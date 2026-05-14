package org.chatterjay.patternwrap.mixin;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PatternEncodingTermScreen.class, remap = false)
public class PatternEncodingTermScreenMixin {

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

    public int patternwrap$getBtnX() { return patternwrap$btnX; }
    public int patternwrap$getBtnY() { return patternwrap$btnY; }
    public int patternwrap$getBtnSize() { return BTN_SIZE; }

    @Inject(method = "updateBeforeRender", at = @At("HEAD"))
    private void patternwrap$updatePos(CallbackInfo ci) {
        if (patternwrap$btnX == 0) patternwrap$initButtonPos();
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
