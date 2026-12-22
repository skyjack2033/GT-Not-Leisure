package com.science.gtnl.common.recipe.gtnl;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.science.gtnl.api.IRecipePool;
import com.science.gtnl.common.material.GTNLRecipeMaps;

import bartworks.API.recipe.BartWorksRecipeMaps;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTUtility;

public class MicroorganismMasterRecipes implements IRecipePool {

    private static final int FLUID_MULTIPLIER = 1001;

    public RecipeMap<?> MMR = GTNLRecipeMaps.MicroorganismMasterRecipes;

    @Override
    public void loadRecipes() {
        for (GTRecipe oldRecipe : BartWorksRecipeMaps.bacterialVatRecipes.getAllRecipes()) {
            GTRecipe recipe = oldRecipe.copy();

            if (recipe.mSpecialItems instanceof ItemStack stack) {
                ItemStack[] oldInputs = recipe.mInputs;

                ItemStack[] newInputs = new ItemStack[oldInputs.length + 1];
                System.arraycopy(oldInputs, 0, newInputs, 0, oldInputs.length);
                newInputs[oldInputs.length] = GTUtility.copyAmountUnsafe(0, stack);

                recipe.mInputs = newInputs;
            }

            applyFluidMultiplier(recipe);
            recipe.mSpecialItems = null;
            recipe.isNBTSensitive = true;
            MMR.add(recipe);
        }
    }

    private static void applyFluidMultiplier(GTRecipe recipe) {
        if (recipe.mFluidInputs == null || recipe.mFluidInputs.length == 0
            || recipe.mFluidOutputs == null
            || recipe.mFluidOutputs.length == 0) return;

        FluidStack input = recipe.mFluidInputs[0];
        FluidStack output = recipe.mFluidOutputs[0];
        if (input == null || output == null || input.amount <= 0 || output.amount <= 0) return;

        int multiplier = Math.min(FLUID_MULTIPLIER, Integer.MAX_VALUE / Math.max(input.amount, output.amount));
        input.amount *= multiplier;
        output.amount *= multiplier;
    }
}
