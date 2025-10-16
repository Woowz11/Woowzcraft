package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class LockIconButton extends Button {
   private boolean locked;

   public LockIconButton(int $$0, int $$1, Button.OnPress $$2) {
      super($$0, $$1, 20, 20, Component.translatable("narrator.button.difficulty_lock"), $$2, DEFAULT_NARRATION);
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return CommonComponents.joinForNarration(
         super.createNarrationMessage(),
         this.isLocked()
            ? Component.translatable("narrator.button.difficulty_lock.locked")
            : Component.translatable("narrator.button.difficulty_lock.unlocked")
      );
   }

   public boolean isLocked() {
      return this.locked;
   }

   public void setLocked(boolean $$0) {
      this.locked = $$0;
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      LockIconButton.Icon $$4;
      if (!this.active) {
         $$4 = this.locked ? LockIconButton.Icon.LOCKED_DISABLED : LockIconButton.Icon.UNLOCKED_DISABLED;
      } else if (this.isHoveredOrFocused()) {
         $$4 = this.locked ? LockIconButton.Icon.LOCKED_HOVER : LockIconButton.Icon.UNLOCKED_HOVER;
      } else {
         $$4 = this.locked ? LockIconButton.Icon.LOCKED : LockIconButton.Icon.UNLOCKED;
      }

      $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$4.sprite, this.getX(), this.getY(), this.width, this.height);
   }

   static enum Icon {
      LOCKED(ResourceLocation.withDefaultNamespace("widget/locked_button")),
      LOCKED_HOVER(ResourceLocation.withDefaultNamespace("widget/locked_button_highlighted")),
      LOCKED_DISABLED(ResourceLocation.withDefaultNamespace("widget/locked_button_disabled")),
      UNLOCKED(ResourceLocation.withDefaultNamespace("widget/unlocked_button")),
      UNLOCKED_HOVER(ResourceLocation.withDefaultNamespace("widget/unlocked_button_highlighted")),
      UNLOCKED_DISABLED(ResourceLocation.withDefaultNamespace("widget/unlocked_button_disabled"));

      final ResourceLocation sprite;

      private Icon(final ResourceLocation param3) {
         this.sprite = $$0;
      }
   }
}
