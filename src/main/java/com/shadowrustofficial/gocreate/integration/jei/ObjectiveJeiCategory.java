package com.shadowrustofficial.gocreate.integration.jei;
import com.shadowrustofficial.gocreate.client.ClientProgressCache;
import com.shadowrustofficial.gocreate.progression.ObjectiveDefinition;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import java.util.List;
public final class ObjectiveJeiCategory implements IRecipeCategory<ObjectiveRecipe> {
 public static final RecipeType<ObjectiveRecipe> TYPE=RecipeType.create("gocreate_civilisation","objectives",ObjectiveRecipe.class);
 private final IDrawable icon;
 public ObjectiveJeiCategory(IGuiHelper helper){icon=helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,Items.WRITABLE_BOOK.getDefaultInstance());}
 @Override public RecipeType<ObjectiveRecipe> getRecipeType(){return TYPE;}
 @Override public Component getTitle(){return Component.literal("Go Create Objectives");}
 @Override public IDrawable getIcon(){return icon;}
 @Override public int getWidth(){return 176;}
 @Override public int getHeight(){return 112;}
 @Override public void setRecipe(IRecipeLayoutBuilder builder,ObjectiveRecipe recipe,IFocusGroup focuses){}
 @Override public ResourceLocation getRegistryName(ObjectiveRecipe recipe){return ResourceLocation.fromNamespaceAndPath("gocreate_civilisation",recipe.objective().id().replace('.','/'));}
 @Override public void draw(ObjectiveRecipe recipe,IRecipeSlotsView slots,GuiGraphics graphics,double mouseX,double mouseY){
  ObjectiveDefinition o=recipe.objective();Font font=Minecraft.getInstance().font;
  boolean complete=ClientProgressCache.complete(o.id());boolean unlocked=o.prerequisites().stream().allMatch(ClientProgressCache::complete);
  graphics.drawString(font,o.title(),5,5,complete?0xFF8EC69A:0xFFE6D5B8,false);
  String state=complete?"COMPLETE":!unlocked?"LOCKED":o.category().name().equals("OPTIONAL")?"OPTIONAL":"ACTIVE";
  graphics.drawString(font,"TIER "+o.era().tier()+"  •  "+state,5,20,0xFFB6BBC3,false);
  int y=34;List<net.minecraft.util.FormattedCharSequence> lines=font.split(Component.literal(o.description()),166);
  for(var line:lines){if(y>76)break;graphics.drawString(font,line,5,y,0xFFD1D4D8,false);y+=10;}
  graphics.drawString(font,"REWARD  "+o.reward().experiencePoints()+" XP",5,83,0xFFB6CDAF,false);
  graphics.drawString(font,o.skippable()?"SKIP  "+o.skipExperiencePoints()+" XP":"NOT SKIPPABLE",5,96,0xFFD8B77C,false);
 }
}
