package org.chatterjay.patternwrap.mixin;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AEBaseScreen.class, remap = false)
public class AEBaseScreenMixin {

    @Unique
    private static final int BTN_SIZE = 18;

    @Inject(method = "render", at = @At("RETURN"))
    private void patternwrap$onRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!((Object) this instanceof PatternEncodingTermScreen)) return;

        boolean active = WrapAsBookHandler.isActive();
        int btnX = ((AEBaseScreen<?>) (Object) this).getGuiLeft() + ((AEBaseScreen<?>) (Object) this).getXSize() - BTN_SIZE - 8;
        int btnY = ((AEBaseScreen<?>) (Object) this).getGuiTop() + 6;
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
}
