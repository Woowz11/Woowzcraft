package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

public class Checkbox extends AbstractButton {
   private static final ResourceLocation CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_selected_highlighted");
   private static final ResourceLocation CHECKBOX_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_selected");
   private static final ResourceLocation CHECKBOX_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_highlighted");
   private static final ResourceLocation CHECKBOX_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox");
   private static final int TEXT_COLOR = -2039584;
   private static final int SPACING = 4;
   private static final int BOX_PADDING = 8;
   private boolean selected;
   private final Checkbox.OnValueChange onValueChange;
   private final MultiLineTextWidget textWidget;

   Checkbox(int $$0, int $$1, int $$2, Component $$3, Font $$4, boolean $$5, Checkbox.OnValueChange $$6) {
      super($$0, $$1, 0, 0, $$3);
      this.width = this.getAdjustedWidth($$2, $$3, $$4);
      this.textWidget = new MultiLineTextWidget($$3, $$4).setMaxWidth(this.width).setColor(-2039584);
      this.height = this.getAdjustedHeight($$4);
      this.selected = $$5;
      this.onValueChange = $$6;
   }

   private int getAdjustedWidth(int $$0, Component $$1, Font $$2) {
      return Math.min(getDefaultWidth($$1, $$2), $$0);
   }

   private int getAdjustedHeight(Font $$0) {
      return Math.max(getBoxSize($$0), this.textWidget.getHeight());
   }

   static int getDefaultWidth(Component $$0, Font $$1) {
      return getBoxSize($$1) + 4 + $$1.width($$0);
   }

   public static Checkbox.Builder builder(Component $$0, Font $$1) {
      return new Checkbox.Builder($$0, $$1);
   }

   public static int getBoxSize(Font $$0) {
      return 9 + 8;
   }

   @Override
   public void onPress(InputWithModifiers $$0) {
      this.selected = !this.selected;
      this.onValueChange.onValueChange(this, this.selected);
   }

   public boolean selected() {
      return this.selected;
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      $$0.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         if (this.isFocused()) {
            $$0.add(NarratedElementType.USAGE, Component.translatable("narration.checkbox.usage.focused"));
         } else {
            $$0.add(NarratedElementType.USAGE, Component.translatable("narration.checkbox.usage.hovered"));
         }
      }
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      Font $$5 = $$4.font;
      ResourceLocation $$6;
      if (this.selected) {
         $$6 = this.isFocused() ? CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE : CHECKBOX_SELECTED_SPRITE;
      } else {
         $$6 = this.isFocused() ? CHECKBOX_HIGHLIGHTED_SPRITE : CHECKBOX_SPRITE;
      }

      int $$8 = getBoxSize($$5);
      $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$6, this.getX(), this.getY(), $$8, $$8, ARGB.white(this.alpha));
      int $$9 = this.getX() + $$8 + 4;
      int $$10 = this.getY() + $$8 / 2 - this.textWidget.getHeight() / 2;
      this.textWidget.setPosition($$9, $$10);
      this.textWidget.renderWidget($$0, $$1, $$2, $$3);
   }

   public static class Builder {
      private final Component message;
      private final Font font;
      private int maxWidth;
      private int x = 0;
      private int y = 0;
      private Checkbox.OnValueChange onValueChange = Checkbox.OnValueChange.NOP;
      private boolean selected = false;
      @Nullable
      private OptionInstance<Boolean> option = null;
      @Nullable
      private Tooltip tooltip = null;

      Builder(Component $$0, Font $$1) {
         this.message = $$0;
         this.font = $$1;
         this.maxWidth = Checkbox.getDefaultWidth($$0, $$1);
      }

      public Checkbox.Builder pos(int $$0, int $$1) {
         this.x = $$0;
         this.y = $$1;
         return this;
      }

      public Checkbox.Builder onValueChange(Checkbox.OnValueChange $$0) {
         this.onValueChange = $$0;
         return this;
      }

      public Checkbox.Builder selected(boolean $$0) {
         this.selected = $$0;
         this.option = null;
         return this;
      }

      public Checkbox.Builder selected(OptionInstance<Boolean> $$0) {
         this.option = $$0;
         this.selected = $$0.get();
         return this;
      }

      public Checkbox.Builder tooltip(Tooltip $$0) {
         this.tooltip = $$0;
         return this;
      }

      public Checkbox.Builder maxWidth(int $$0) {
         this.maxWidth = $$0;
         return this;
      }

      public Checkbox build() {
         Checkbox.OnValueChange $$0 = this.option == null ? this.onValueChange : ($$0x, $$1x) -> {
            this.option.set($$1x);
            this.onValueChange.onValueChange($$0x, $$1x);
         };
         Checkbox $$1 = new Checkbox(this.x, this.y, this.maxWidth, this.message, this.font, this.selected, $$0);
         $$1.setTooltip(this.tooltip);
         return $$1;
      }
   }

   public interface OnValueChange {
      Checkbox.OnValueChange NOP = ($$0, $$1) -> {
      };

      void onValueChange(Checkbox var1, boolean var2);
   }
}
