package net.minecraft.client.gui.screens.packs;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.util.FormattedCharSequence;

public class TransferableSelectionList extends ObjectSelectionList<TransferableSelectionList.Entry> {
   static final ResourceLocation SELECT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/select_highlighted");
   static final ResourceLocation SELECT_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/select");
   static final ResourceLocation UNSELECT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/unselect_highlighted");
   static final ResourceLocation UNSELECT_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/unselect");
   static final ResourceLocation MOVE_UP_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_up_highlighted");
   static final ResourceLocation MOVE_UP_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_up");
   static final ResourceLocation MOVE_DOWN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_down_highlighted");
   static final ResourceLocation MOVE_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_down");
   static final Component INCOMPATIBLE_TITLE = Component.translatable("pack.incompatible");
   static final Component INCOMPATIBLE_CONFIRM_TITLE = Component.translatable("pack.incompatible.confirm.title");
   private static final int ENTRY_PADDING = 2;
   private final Component title;
   final PackSelectionScreen screen;

   public TransferableSelectionList(Minecraft $$0, PackSelectionScreen $$1, int $$2, int $$3, Component $$4) {
      super($$0, $$2, $$3, 33, 36);
      this.screen = $$1;
      this.title = $$4;
      this.centerListVertically = false;
   }

   @Override
   public int getRowWidth() {
      return this.width - 4;
   }

   @Override
   protected int scrollBarX() {
      return this.getRight() - 6;
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      return this.getSelected() != null ? this.getSelected().keyPressed($$0) : super.keyPressed($$0);
   }

   public void updateList(Stream<PackSelectionModel.Entry> $$0, @Nullable PackSelectionModel.EntryBase $$1) {
      this.clearEntries();
      Component $$2 = Component.empty().append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
      this.addEntry(new TransferableSelectionList.HeaderEntry(this, this.minecraft.font, $$2), (int)(9.0F * 1.5F));
      this.setSelected(null);
      $$0.forEach($$1x -> {
         TransferableSelectionList.PackEntry $$2xx = new TransferableSelectionList.PackEntry(this.minecraft, this, $$1x);
         this.addEntry($$2xx);
         if ($$1 != null && $$1.getId().equals($$1x.getId())) {
            this.screen.setFocused(this);
            this.setFocused($$2xx);
         }
      });
   }

   public abstract class Entry extends ObjectSelectionList.Entry<TransferableSelectionList.Entry> {
      @Override
      public int getWidth() {
         return super.getWidth() - (TransferableSelectionList.this.scrollbarVisible() ? 6 : 0);
      }

      public abstract String getPackId();
   }

   public class HeaderEntry extends TransferableSelectionList.Entry {
      private final Font font;
      private final Component text;

      public HeaderEntry(final TransferableSelectionList param1, final Font param2, final Component param3) {
         this.font = $$1;
         this.text = $$2;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.drawCenteredString(this.font, this.text, this.getX() + this.getWidth() / 2, this.getContentYMiddle() - 9 / 2, -1);
      }

      @Override
      public Component getNarration() {
         return this.text;
      }

      @Override
      public String getPackId() {
         return "";
      }
   }

   public class PackEntry extends TransferableSelectionList.Entry {
      private static final int MAX_DESCRIPTION_WIDTH_PIXELS = 157;
      private static final int MAX_NAME_WIDTH_PIXELS = 157;
      private static final String TOO_LONG_NAME_SUFFIX = "...";
      private final TransferableSelectionList parent;
      protected final Minecraft minecraft;
      private final PackSelectionModel.Entry pack;
      private final FormattedCharSequence nameDisplayCache;
      private final MultiLineLabel descriptionDisplayCache;
      private final FormattedCharSequence incompatibleNameDisplayCache;
      private final MultiLineLabel incompatibleDescriptionDisplayCache;

      public PackEntry(final Minecraft param2, final TransferableSelectionList param3, final PackSelectionModel.Entry param4) {
         this.minecraft = $$1;
         this.pack = $$3;
         this.parent = $$2;
         this.nameDisplayCache = cacheName($$1, $$3.getTitle());
         this.descriptionDisplayCache = cacheDescription($$1, $$3.getExtendedDescription());
         this.incompatibleNameDisplayCache = cacheName($$1, TransferableSelectionList.INCOMPATIBLE_TITLE);
         this.incompatibleDescriptionDisplayCache = cacheDescription($$1, $$3.getCompatibility().getDescription());
      }

      private static FormattedCharSequence cacheName(Minecraft $$0, Component $$1) {
         int $$2 = $$0.font.width($$1);
         if ($$2 > 157) {
            FormattedText $$3 = FormattedText.composite($$0.font.substrByWidth($$1, 157 - $$0.font.width("...")), FormattedText.of("..."));
            return Language.getInstance().getVisualOrder($$3);
         } else {
            return $$1.getVisualOrderText();
         }
      }

      private static MultiLineLabel cacheDescription(Minecraft $$0, Component $$1) {
         return MultiLineLabel.create($$0.font, 157, 2, $$1);
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.pack.getTitle());
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         PackCompatibility $$5 = this.pack.getCompatibility();
         if (!$$5.isCompatible()) {
            int $$6 = this.getContentX() - 1;
            int $$7 = this.getContentY() - 1;
            int $$8 = this.getContentRight() + 1;
            int $$9 = this.getContentBottom() + 1;
            $$0.fill($$6, $$7, $$8, $$9, -8978432);
         }

         $$0.blit(RenderPipelines.GUI_TEXTURED, this.pack.getIconTexture(), this.getContentX(), this.getContentY(), 0.0F, 0.0F, 32, 32, 32, 32);
         FormattedCharSequence $$10 = this.nameDisplayCache;
         MultiLineLabel $$11 = this.descriptionDisplayCache;
         if (this.showHoverOverlay() && (this.minecraft.options.touchscreen().get() || $$3 || this.parent.getSelected() == this && this.parent.isFocused())) {
            $$0.fill(this.getContentX(), this.getContentY(), this.getContentX() + 32, this.getContentY() + 32, -1601138544);
            int $$12 = $$1 - this.getContentX();
            int $$13 = $$2 - this.getContentY();
            if (!this.pack.getCompatibility().isCompatible()) {
               $$10 = this.incompatibleNameDisplayCache;
               $$11 = this.incompatibleDescriptionDisplayCache;
            }

            if (this.pack.canSelect()) {
               if ($$12 < 32) {
                  $$0.blitSprite(
                     RenderPipelines.GUI_TEXTURED, TransferableSelectionList.SELECT_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32
                  );
               } else {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TransferableSelectionList.SELECT_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               }
            } else {
               if (this.pack.canUnselect()) {
                  if ($$12 < 16) {
                     $$0.blitSprite(
                        RenderPipelines.GUI_TEXTURED, TransferableSelectionList.UNSELECT_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32
                     );
                  } else {
                     $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TransferableSelectionList.UNSELECT_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
                  }
               }

               if (this.pack.canMoveUp()) {
                  if ($$12 < 32 && $$12 > 16 && $$13 < 16) {
                     $$0.blitSprite(
                        RenderPipelines.GUI_TEXTURED, TransferableSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32
                     );
                  } else {
                     $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TransferableSelectionList.MOVE_UP_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
                  }
               }

               if (this.pack.canMoveDown()) {
                  if ($$12 < 32 && $$12 > 16 && $$13 > 16) {
                     $$0.blitSprite(
                        RenderPipelines.GUI_TEXTURED, TransferableSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32
                     );
                  } else {
                     $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TransferableSelectionList.MOVE_DOWN_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
                  }
               }
            }
         }

         $$0.drawString(this.minecraft.font, $$10, this.getContentX() + 32 + 2, this.getContentY() + 1, -1);
         $$11.render($$0, MultiLineLabel.Align.LEFT, this.getContentX() + 32 + 2, this.getContentY() + 12, 10, true, -8355712);
      }

      @Override
      public String getPackId() {
         return this.pack.getId();
      }

      private boolean showHoverOverlay() {
         return !this.pack.isFixedPosition() || !this.pack.isRequired();
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isConfirmation()) {
            this.keyboardSelection();
            return true;
         } else {
            if ($$0.hasShiftDown()) {
               if ($$0.isUp()) {
                  this.keyboardMoveUp();
                  return true;
               }

               if ($$0.isDown()) {
                  this.keyboardMoveDown();
                  return true;
               }
            }

            return super.keyPressed($$0);
         }
      }

      public void keyboardSelection() {
         if (this.pack.canSelect()) {
            this.handlePackSelection();
         } else if (this.pack.canUnselect()) {
            this.pack.unselect();
         }
      }

      private void keyboardMoveUp() {
         if (this.pack.canMoveUp()) {
            this.pack.moveUp();
         }
      }

      private void keyboardMoveDown() {
         if (this.pack.canMoveDown()) {
            this.pack.moveDown();
         }
      }

      private void handlePackSelection() {
         if (this.pack.getCompatibility().isCompatible()) {
            this.pack.select();
         } else {
            Component $$0 = this.pack.getCompatibility().getConfirmation();
            this.minecraft.setScreen(new ConfirmScreen($$0x -> {
               this.minecraft.setScreen(this.parent.screen);
               if ($$0x) {
                  this.pack.select();
               }
            }, TransferableSelectionList.INCOMPATIBLE_CONFIRM_TITLE, $$0));
         }
      }

      @Override
      public boolean shouldTakeFocusAfterInteraction() {
         return TransferableSelectionList.this.children().stream().anyMatch($$0 -> $$0.getPackId().equals(this.getPackId()));
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         double $$2 = $$0.x() - (double)this.getX();
         double $$3 = $$0.y() - (double)this.getY();
         if (this.showHoverOverlay() && $$2 <= 32.0) {
            this.parent.screen.clearSelected();
            if (this.pack.canSelect()) {
               this.handlePackSelection();
               return true;
            }

            if ($$2 < 16.0 && this.pack.canUnselect()) {
               this.pack.unselect();
               return true;
            }

            if ($$2 > 16.0 && $$3 < 16.0 && this.pack.canMoveUp()) {
               this.pack.moveUp();
               return true;
            }

            if ($$2 > 16.0 && $$3 > 16.0 && this.pack.canMoveDown()) {
               this.pack.moveDown();
               return true;
            }
         }

         return super.mouseClicked($$0, $$1);
      }
   }
}
