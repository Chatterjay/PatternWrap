package org.chatterjay.patternwrap.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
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
    private static final int BTN_SIZE = 18;

    @Unique
    private Screen patternwrap$capturedParent;

    @Inject(method = "open", at = @At("HEAD"), remap = false)
    private void patternwrap$onOpen(CallbackInfo ci) {
        this.patternwrap$capturedParent = Minecraft.getInstance().screen;
    }

    @Unique
    private Screen patternwrap$getEffectiveParent() {
        if (parentScreen != null) return parentScreen;
        if (patternwrap$capturedParent != null) return patternwrap$capturedParent;
        return null;
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void patternwrap$onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Screen effectiveParent = patternwrap$getEffectiveParent();
        if (!(effectiveParent instanceof appeng.client.gui.me.items.PatternEncodingTermScreen)) return;

        boolean active = WrapAsBookHandler.isActive();
        int w = ((Screen) (Object) this).width;
        int guiLeft = (w - 198) / 2; // JEI's minGuiWidth = 198
        int btnX = guiLeft + 198 + 2; // right of JEI's recipe panel, like EMI style
        int btnY = 50;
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
        Screen effectiveParent = patternwrap$getEffectiveParent();
        if (!(effectiveParent instanceof appeng.client.gui.me.items.PatternEncodingTermScreen)) return;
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
