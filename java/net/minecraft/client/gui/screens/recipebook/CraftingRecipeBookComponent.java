package net.minecraft.client.gui.screens.recipebook;

import java.lang.runtime.SwitchBootstraps;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public class CraftingRecipeBookComponent extends RecipeBookComponent<AbstractCraftingMenu> {
   private static final WidgetSprites FILTER_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/filter_enabled"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_disabled"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_enabled_highlighted"),
      ResourceLocation.withDefaultNamespace("recipe_book/filter_disabled_highlighted")
   );
   private static final Component ONLY_CRAFTABLES_TOOLTIP = Component.translatable("gui.recipebook.toggleRecipes.craftable");
   private static final List<RecipeBookComponent.TabInfo> TABS = List.of(
      new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.CRAFTING),
      new RecipeBookComponent.TabInfo(Items.IRON_AXE, Items.GOLDEN_SWORD, RecipeBookCategories.CRAFTING_EQUIPMENT),
      new RecipeBookComponent.TabInfo(Items.BRICKS, RecipeBookCategories.CRAFTING_BUILDING_BLOCKS),
      new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.APPLE, RecipeBookCategories.CRAFTING_MISC),
      new RecipeBookComponent.TabInfo(Items.REDSTONE, RecipeBookCategories.CRAFTING_REDSTONE)
   );

   public CraftingRecipeBookComponent(AbstractCraftingMenu $$0) {
      super($$0, TABS);
   }

   @Override
   protected boolean isCraftingSlot(Slot $$0) {
      return this.menu.getResultSlot() == $$0 || this.menu.getInputGridSlots().contains($$0);
   }

   private boolean canDisplay(RecipeDisplay $$0) {
      int $$1 = this.menu.getGridWidth();
      int $$2 = this.menu.getGridHeight();
      Objects.requireNonNull($$0);
      byte var5 = 0;

      return switch(SwitchBootstraps.typeSwitch<"typeSwitch",ShapedCraftingRecipeDisplay,ShapelessCraftingRecipeDisplay>($$0, var5)) {
         case 0 -> {
            ShapedCraftingRecipeDisplay $$3 = (ShapedCraftingRecipeDisplay)$$0;
            yield $$1 >= $$3.width() && $$2 >= $$3.height();
         }
         case 1 -> {
            ShapelessCraftingRecipeDisplay $$4 = (ShapelessCraftingRecipeDisplay)$$0;
            yield $$1 * $$2 >= $$4.ingredients().size();
         }
         default -> false;
      };
   }

   @Override
   protected void fillGhostRecipe(GhostSlots $$0, RecipeDisplay $$1, ContextMap $$2) {
      $$0.setResult(this.menu.getResultSlot(), $$2, $$1.result());
      Objects.requireNonNull($$1);
      byte var5 = 0;
      switch(SwitchBootstraps.typeSwitch<"typeSwitch",ShapedCraftingRecipeDisplay,ShapelessCraftingRecipeDisplay>($$1, var5)) {
         case 0:
            ShapedCraftingRecipeDisplay $$3 = (ShapedCraftingRecipeDisplay)$$1;
            List<Slot> $$4 = this.menu.getInputGridSlots();
            PlaceRecipeHelper.placeRecipe(
               this.menu.getGridWidth(), this.menu.getGridHeight(), $$3.width(), $$3.height(), $$3.ingredients(), ($$3x, $$4, $$5x, $$6x) -> {
                  Slot $$7xx = (Slot)$$4.get($$4);
                  $$0.setInput($$7xx, $$2, $$3x);
               }
            );
            break;
         case 1:
            ShapelessCraftingRecipeDisplay $$5 = (ShapelessCraftingRecipeDisplay)$$1;
            List<Slot> $$6 = this.menu.getInputGridSlots();
            int $$7 = Math.min($$5.ingredients().size(), $$6.size());

            for(int $$8 = 0; $$8 < $$7; ++$$8) {
               $$0.setInput((Slot)$$6.get($$8), $$2, (SlotDisplay)$$5.ingredients().get($$8));
            }
      }
   }

   @Override
   protected void initFilterButtonTextures() {
      this.filterButton.initTextureValues(FILTER_BUTTON_SPRITES);
   }

   @Override
   protected Component getRecipeFilterName() {
      return ONLY_CRAFTABLES_TOOLTIP;
   }

   @Override
   protected void selectMatchingRecipes(RecipeCollection $$0, StackedItemContents $$1) {
      $$0.selectRecipes($$1, this::canDisplay);
   }
}
