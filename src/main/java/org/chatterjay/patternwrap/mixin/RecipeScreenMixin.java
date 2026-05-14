package org.chatterjay.patternwrap.mixin;

import appeng.client.gui.me.items.PatternEncodingTermScreen;
import dev.emi.emi.screen.WidgetGroup;
import org.chatterjay.patternwrap.handler.EmiWrapButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = dev.emi.emi.screen.RecipeScreen.class, remap = false)
public abstract class RecipeScreenMixin {
    @Shadow(remap = false)
    private int backgroundWidth;

    @Shadow(remap = false)
    private int x;

    @Shadow(remap = false)
    private int y;

    @Shadow(remap = false)
    private List<WidgetGroup> currentPage;

    @Unique
    private EmiWrapButton patternwrap$wrapWidget;

    @Unique
    private void patternwrap$addWidgetToPage() {
        if (currentPage == null || currentPage.isEmpty()) return;
        WidgetGroup first = currentPage.getFirst();

        if (patternwrap$wrapWidget != null) {
            first.widgets.remove(patternwrap$wrapWidget);
        }

        int relX = (x + backgroundWidth + 2) - first.x;
        int relY = (y + 10) - first.y;
        patternwrap$wrapWidget = new EmiWrapButton(relX, relY, 12, 12);
        first.widgets.add(patternwrap$wrapWidget);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void patternwrap$initWidget(CallbackInfo ci) {
        var self = (dev.emi.emi.screen.RecipeScreen) (Object) this;
        if (!(self.old instanceof PatternEncodingTermScreen)) return;

        patternwrap$addWidgetToPage();
    }

    @Inject(method = "setPage(III)V", at = @At("RETURN"))
    private void patternwrap$onSetPage(CallbackInfo ci) {
        var self = (dev.emi.emi.screen.RecipeScreen) (Object) this;
        if (!(self.old instanceof PatternEncodingTermScreen)) return;
        patternwrap$addWidgetToPage();
    }
}
