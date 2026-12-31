package com.shadowrustofficial.gocreate.integration.jei;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
@JeiPlugin
public final class GoCreateJeiPlugin implements IModPlugin {
 @Override public ResourceLocation getPluginUid(){return ResourceLocation.fromNamespaceAndPath("gocreate_civilisation","jei_plugin");}
 @Override public void registerCategories(IRecipeCategoryRegistration registration){registration.addRecipeCategories(new ObjectiveJeiCategory(registration.getJeiHelpers().getGuiHelper()));}
 @Override public void registerRecipes(IRecipeRegistration registration){List<ObjectiveRecipe> recipes=ObjectiveRegistry.all().stream().map(ObjectiveRecipe::new).toList();registration.addRecipes(ObjectiveJeiCategory.TYPE,recipes);}
}
