package org.leodreamer.wildcard_pattern;

import appeng.core.definitions.AEItems;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import net.minecraft.data.recipes.RecipeOutput;

@GTAddon("wildcard_pattern")
public class WildcardGTAddon implements IGTAddon {
    public GTRegistrate getRegistrate() {
        return WildcardPattern.REGISTRATE;
    }

    public void addRecipes(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES
            .recipeBuilder("wildcard_pattern")
            .inputItems(AEItems.BLANK_PATTERN.asItem(), 16)
            .inputItems(ChemicalHelper.get(TagPrefix.plate.value(), GTMaterials.Polyethylene.value(), 4))
            .outputItems(WildcardItems.WILDCARD_PATTERN)
            .duration(200)
            .EUt((long)GTValues.VA[2])
            .save(provider);
    }
}
