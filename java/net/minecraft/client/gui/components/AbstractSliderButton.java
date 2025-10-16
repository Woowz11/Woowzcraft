package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public abstract class AbstractSliderButton extends AbstractWidget {
   private static final ResourceLocation SLIDER_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider");
   private static final ResourceLocation HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_highlighted");
   private static final ResourceLocation SLIDER_HANDLE_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_handle");
   private static final ResourceLocation SLIDER_HANDLE_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_handle_highlighted");
   protected static final int TEXT_MARGIN = 2;
   public static final int DEFAULT_HEIGHT = 20;
   private static final int HANDLE_WIDTH = 8;
   private static final int HANDLE_HALF_WIDTH = 4;
   protected double value;
   private boolean canChangeValue;
   private boolean dragging;

   public AbstractSliderButton(int $$0, int $$1, int $$2, int $$3, Component $$4, double $$5) {
      super($$0, $$1, $$2, $$3, $$4);
      this.value = $$5;
   }

   private ResourceLocation getSprite() {
      return this.isActive() && this.isFocused() && !this.canChangeValue ? HIGHLIGHTED_SPRITE : SLIDER_SPRITE;
   }

   private ResourceLocation getHandleSprite() {
      return !this.isActive() || !this.isHovered && !this.canChangeValue ? SLIDER_HANDLE_SPRITE : SLIDER_HANDLE_HIGHLIGHTED_SPRITE;
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return Component.translatable("gui.narrate.slider", this.getMessage());
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      $$0.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         if (this.isFocused()) {
            if (this.canChangeValue) {
               $$0.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused"));
            } else {
               $$0.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused.keyboard_cannot_change_value"));
            }
         } else {
            $$0.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.hovered"));
         }
      }
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      $$0.blitSprite(RenderPipelines.GUI_TEXTURED, this.getSprite(), this.getX(), this.getY(), this.getWidth(), this.getHeight(), ARGB.white(this.alpha));
      $$0.blitSprite(
         RenderPipelines.GUI_TEXTURED,
         this.getHandleSprite(),
         this.getX() + (int)(this.value * (double)(this.width - 8)),
         this.getY(),
         8,
         this.getHeight(),
         ARGB.white(this.alpha)
      );
      int $$5 = ARGB.color(this.alpha, this.active ? -1 : -6250336);
      this.renderScrollingString($$0, $$4.font, 2, $$5);
      if (this.isHovered()) {
         $$0.requestCursor(this.dragging ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND);
      }
   }

   @Override
   public void onClick(MouseButtonEvent $$0, boolean $$1) {
      this.dragging = this.active;
      this.setValueFromMouse($$0);
   }

   @Override
   public void setFocused(boolean $$0) {
      super.setFocused($$0);
      if (!$$0) {
         this.canChangeValue = false;
      } else {
         InputType $$1 = Minecraft.getInstance().getLastInputType();
         if ($$1 == InputType.MOUSE || $$1 == InputType.KEYBOARD_TAB) {
            this.canChangeValue = true;
         }
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.isSelection()) {
         this.canChangeValue = !this.canChangeValue;
         return true;
      } else {
         if (this.canChangeValue) {
            boolean $$1 = $$0.isLeft();
            boolean $$2 = $$0.isRight();
            if ($$1 || $$2) {
               float $$3 = $$1 ? -1.0F : 1.0F;
               this.setValue(this.value + (double)($$3 / (float)(this.width - 8)));
               return true;
            }
         }

         return false;
      }
   }

   private void setValueFromMouse(MouseButtonEvent $$0) {
      this.setValue(($$0.x() - (double)(this.getX() + 4)) / (double)(this.width - 8));
   }

   private void setValue(double $$0) {
      double $$1 = this.value;
      this.value = Mth.clamp($$0, 0.0, 1.0);
      if ($$1 != this.value) {
         this.applyValue();
      }

      this.updateMessage();
   }

   @Override
   protected void onDrag(MouseButtonEvent $$0, double $$1, double $$2) {
      this.setValueFromMouse($$0);
      super.onDrag($$0, $$1, $$2);
   }

   @Override
   public void playDownSound(SoundManager $$0) {
   }

   @Override
   public void onRelease(MouseButtonEvent $$0) {
      this.dragging = false;
      super.playDownSound(Minecraft.getInstance().getSoundManager());
   }

   protected abstract void updateMessage();

   protected abstract void applyValue();
}
