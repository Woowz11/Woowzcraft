package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class StonecutterScreen extends AbstractContainerScreen<StonecutterMenu> {
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/scroller_disabled");
   private static final ResourceLocation RECIPE_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_selected");
   private static final ResourceLocation RECIPE_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe_highlighted");
   private static final ResourceLocation RECIPE_SPRITE = ResourceLocation.withDefaultNamespace("container/stonecutter/recipe");
   private static final ResourceLocation BG_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/stonecutter.png");
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   private static final int RECIPES_COLUMNS = 4;
   private static final int RECIPES_ROWS = 3;
   private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
   private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
   private static final int SCROLLER_FULL_HEIGHT = 54;
   private static final int RECIPES_X = 52;
   private static final int RECIPES_Y = 14;
   private float scrollOffs;
   private boolean scrolling;
   private int startIndex;
   private boolean displayRecipes;

   public StonecutterScreen(StonecutterMenu $$0, Inventory $$1, Component $$2) {
      super($$0, $$1, $$2);
      $$0.registerUpdateListener(this::containerChanged);
      --this.titleLabelY;
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      this.renderTooltip($$0, $$1, $$2);
   }

   @Override
   protected void renderBg(GuiGraphics $$0, float $$1, int $$2, int $$3) {
      int $$4 = this.leftPos;
      int $$5 = this.topPos;
      $$0.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, $$4, $$5, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      int $$6 = (int)(41.0F * this.scrollOffs);
      ResourceLocation $$7 = this.isScrollBarActive() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
      $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$7, $$4 + 119, $$5 + 15 + $$6, 12, 15);
      int $$8 = this.leftPos + 52;
      int $$9 = this.topPos + 14;
      int $$10 = this.startIndex + 12;
      this.renderButtons($$0, $$2, $$3, $$8, $$9, $$10);
      this.renderRecipes($$0, $$8, $$9, $$10);
   }

   @Override
   protected void renderTooltip(GuiGraphics $$0, int $$1, int $$2) {
      super.renderTooltip($$0, $$1, $$2);
      if (this.displayRecipes) {
         int $$3 = this.leftPos + 52;
         int $$4 = this.topPos + 14;
         int $$5 = this.startIndex + 12;
         SelectableRecipe.SingleInputSet<StonecutterRecipe> $$6 = this.menu.getVisibleRecipes();

         for(int $$7 = this.startIndex; $$7 < $$5 && $$7 < $$6.size(); ++$$7) {
            int $$8 = $$7 - this.startIndex;
            int $$9 = $$3 + $$8 % 4 * 16;
            int $$10 = $$4 + $$8 / 4 * 18 + 2;
            if ($$1 >= $$9 && $$1 < $$9 + 16 && $$2 >= $$10 && $$2 < $$10 + 18) {
               ContextMap $$11 = SlotDisplayContext.fromLevel(this.minecraft.level);
               SlotDisplay $$12 = ((SelectableRecipe.SingleInputEntry)$$6.entries().get($$7)).recipe().optionDisplay();
               $$0.setTooltipForNextFrame(this.font, $$12.resolveForFirstStack($$11), $$1, $$2);
            }
         }
      }
   }

   private void renderButtons(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
      for(int $$6 = this.startIndex; $$6 < $$5 && $$6 < this.menu.getNumberOfVisibleRecipes(); ++$$6) {
         int $$7 = $$6 - this.startIndex;
         int $$8 = $$3 + $$7 % 4 * 16;
         int $$9 = $$7 / 4;
         int $$10 = $$4 + $$9 * 18 + 2;
         ResourceLocation $$11;
         if ($$6 == this.menu.getSelectedRecipeIndex()) {
            $$11 = RECIPE_SELECTED_SPRITE;
         } else if ($$1 >= $$8 && $$2 >= $$10 && $$1 < $$8 + 16 && $$2 < $$10 + 18) {
            $$11 = RECIPE_HIGHLIGHTED_SPRITE;
         } else {
            $$11 = RECIPE_SPRITE;
         }

         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$11, $$8, $$10 - 1, 16, 18);
      }
   }

   private void renderRecipes(GuiGraphics $$0, int $$1, int $$2, int $$3) {
      SelectableRecipe.SingleInputSet<StonecutterRecipe> $$4 = this.menu.getVisibleRecipes();
      ContextMap $$5 = SlotDisplayContext.fromLevel(this.minecraft.level);

      for(int $$6 = this.startIndex; $$6 < $$3 && $$6 < $$4.size(); ++$$6) {
         int $$7 = $$6 - this.startIndex;
         int $$8 = $$1 + $$7 % 4 * 16;
         int $$9 = $$7 / 4;
         int $$10 = $$2 + $$9 * 18 + 2;
         SlotDisplay $$11 = ((SelectableRecipe.SingleInputEntry)$$4.entries().get($$6)).recipe().optionDisplay();
         $$0.renderItem($$11.resolveForFirstStack($$5), $$8, $$10);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      this.scrolling = false;
      if (this.displayRecipes) {
         int $$2 = this.leftPos + 52;
         int $$3 = this.topPos + 14;
         int $$4 = this.startIndex + 12;

         for(int $$5 = this.startIndex; $$5 < $$4; ++$$5) {
            int $$6 = $$5 - this.startIndex;
            double $$7 = $$0.x() - (double)($$2 + $$6 % 4 * 16);
            double $$8 = $$0.y() - (double)($$3 + $$6 / 4 * 18);
            if ($$7 >= 0.0 && $$8 >= 0.0 && $$7 < 16.0 && $$8 < 18.0 && this.menu.clickMenuButton(this.minecraft.player, $$5)) {
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
               this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, $$5);
               return true;
            }
         }

         $$2 = this.leftPos + 119;
         $$3 = this.topPos + 9;
         if ($$0.x() >= (double)$$2 && $$0.x() < (double)($$2 + 12) && $$0.y() >= (double)$$3 && $$0.y() < (double)($$3 + 54)) {
            this.scrolling = true;
         }
      }

      return super.mouseClicked($$0, $$1);
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent $$0, double $$1, double $$2) {
      if (this.scrolling && this.isScrollBarActive()) {
         int $$3 = this.topPos + 14;
         int $$4 = $$3 + 54;
         this.scrollOffs = ((float)$$0.y() - (float)$$3 - 7.5F) / ((float)($$4 - $$3) - 15.0F);
         this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
         this.startIndex = (int)((double)(this.scrollOffs * (float)this.getOffscreenRows()) + 0.5) * 4;
         return true;
      } else {
         return super.mouseDragged($$0, $$1, $$2);
      }
   }

   @Override
   public boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      if (super.mouseScrolled($$0, $$1, $$2, $$3)) {
         return true;
      } else {
         if (this.isScrollBarActive()) {
            int $$4 = this.getOffscreenRows();
            float $$5 = (float)$$3 / (float)$$4;
            this.scrollOffs = Mth.clamp(this.scrollOffs - $$5, 0.0F, 1.0F);
            this.startIndex = (int)((double)(this.scrollOffs * (float)$$4) + 0.5) * 4;
         }

         return true;
      }
   }

   private boolean isScrollBarActive() {
      return this.displayRecipes && this.menu.getNumberOfVisibleRecipes() > 12;
   }

   protected int getOffscreenRows() {
      return (this.menu.getNumberOfVisibleRecipes() + 4 - 1) / 4 - 3;
   }

   private void containerChanged() {
      this.displayRecipes = this.menu.hasInputItem();
      if (!this.displayRecipes) {
         this.scrollOffs = 0.0F;
         this.startIndex = 0;
      }
   }
}
