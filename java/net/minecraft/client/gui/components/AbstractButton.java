package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

public abstract class AbstractButton extends AbstractWidget {
   protected static final int TEXT_MARGIN = 2;
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/button"),
      ResourceLocation.withDefaultNamespace("widget/button_disabled"),
      ResourceLocation.withDefaultNamespace("widget/button_highlighted")
   );

   public AbstractButton(int $$0, int $$1, int $$2, int $$3, Component $$4) {
      super($$0, $$1, $$2, $$3, $$4);
   }

   public abstract void onPress(InputWithModifiers var1);

   @Override
   protected void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      $$0.blitSprite(
         RenderPipelines.GUI_TEXTURED,
         SPRITES.get(this.active, this.isHoveredOrFocused()),
         this.getX(),
         this.getY(),
         this.getWidth(),
         this.getHeight(),
         ARGB.white(this.alpha)
      );
      int $$5 = ARGB.color(this.alpha, this.active ? -1 : -6250336);
      this.renderString($$0, $$4.font, $$5);
      if (this.isHovered()) {
         $$0.requestCursor(this.isActive() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
      }
   }

   public void renderString(GuiGraphics $$0, Font $$1, int $$2) {
      this.renderScrollingString($$0, $$1, 2, $$2);
   }

   @Override
   public void onClick(MouseButtonEvent $$0, boolean $$1) {
      this.onPress($$0);
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (!this.isActive()) {
         return false;
      } else if ($$0.isSelection()) {
         this.playDownSound(Minecraft.getInstance().getSoundManager());
         this.onPress($$0);
         return true;
      } else {
         return false;
      }
   }
}
