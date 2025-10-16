package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxMenu;

public class ShulkerBoxScreen extends AbstractContainerScreen<ShulkerBoxMenu> {
   private static final ResourceLocation CONTAINER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/shulker_box.png");

   public ShulkerBoxScreen(ShulkerBoxMenu $$0, Inventory $$1, Component $$2) {
      super($$0, $$1, $$2);
      ++this.imageHeight;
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
      $$0.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE, $$4, $$5, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
   }
}
