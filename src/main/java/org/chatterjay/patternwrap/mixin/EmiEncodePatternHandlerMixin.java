package org.chatterjay.patternwrap.mixin;

import appeng.integration.modules.emi.EmiEncodePatternHandler;
import appeng.integration.modules.itemlists.EncodingHelper;
import appeng.menu.me.items.PatternEncodingTermMenu;
import dev.emi.emi.api.recipe.EmiRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.chatterjay.patternwrap.handler.WrapAsBookHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EmiEncodePatternHandler.class, remap = false)
public class EmiEncodePatternHandlerMixin {

    @Inject(method = "transferRecipe", at = @At("RETURN"), require = 0)
    private void patternwrap$afterTransfer(PatternEncodingTermMenu menu, RecipeHolder<?> holder, EmiRecipe emiRecipe, boolean doTransfer, CallbackInfoReturnable<?> cir) {
        if (!doTransfer) return;
        if (holder == null || holder.value() == null) return;

        Recipe<?> recipe = holder.value();
        if (EncodingHelper.isSupportedCraftingRecipe(recipe)) return;

        var output = emiRecipe.getOutputs().isEmpty() ? null : emiRecipe.getOutputs().getFirst();
        WrapAsBookHandler.applyWrap(menu, output, doTransfer);
    }
}
