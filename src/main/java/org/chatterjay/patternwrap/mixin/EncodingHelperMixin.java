package org.chatterjay.patternwrap.mixin;

import appeng.api.stacks.GenericStack;
import appeng.integration.modules.itemlists.EncodingHelper;
import appeng.menu.me.items.PatternEncodingTermMenu;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = EncodingHelper.class, remap = false)
public class EncodingHelperMixin {

    @Inject(method = "encodeProcessingRecipe", at = @At("RETURN"))
    private static void patternwrap$afterEncodeProcessing(
            PatternEncodingTermMenu menu,
            List<List<GenericStack>> inputs,
            List<GenericStack> outputs,
            CallbackInfo ci) {
        WrapAsBookHandler.applyWrap(menu, outputs);
    }
}
