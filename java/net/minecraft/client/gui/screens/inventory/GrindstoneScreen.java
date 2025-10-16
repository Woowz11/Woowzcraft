package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.GrindstoneMenu;

public class GrindstoneScreen extends AbstractContainerScreen<GrindstoneMenu> {
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/grindstone/error");
   private static final ResourceLocation GRINDSTONE_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/grindstone.png");

   public GrindstoneScreen(GrindstoneMenu $$0, Inventory $$1, Component $$2) {
      super($$0, $$1, $$2);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      this.renderTooltip($$0, $$1, $$2);
   }

   @Override
   protected void renderBg(GuiGraphics $$0, float $$1, int $$2, int $$3) {
      int $$4 = (this.width - this.imageWidth) / 2;
      int $$5 = (this.height - this.imageHeight) / 2;
      $$0.blit(RenderPipelines.GUI_TEXTURED, GRINDSTONE_LOCATION, $$4, $$5, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ERROR_SPRITE, $$4 + 92, $$5 + 31, 28, 21);
      }
   }
}
