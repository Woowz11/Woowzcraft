package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public class MerchantScreen extends AbstractContainerScreen<MerchantMenu> {
   private static final ResourceLocation OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/out_of_stock");
   private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace(
      "container/villager/experience_bar_background"
   );
   private static final ResourceLocation EXPERIENCE_BAR_CURRENT_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/experience_bar_current");
   private static final ResourceLocation EXPERIENCE_BAR_RESULT_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/experience_bar_result");
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller_disabled");
   private static final ResourceLocation TRADE_ARROW_OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow_out_of_stock");
   private static final ResourceLocation TRADE_ARROW_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow");
   private static final ResourceLocation DISCOUNT_STRIKETHRUOGH_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/discount_strikethrough");
   private static final ResourceLocation VILLAGER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/villager.png");
   private static final int TEXTURE_WIDTH = 512;
   private static final int TEXTURE_HEIGHT = 256;
   private static final int MERCHANT_MENU_PART_X = 99;
   private static final int PROGRESS_BAR_X = 136;
   private static final int PROGRESS_BAR_Y = 16;
   private static final int SELL_ITEM_1_X = 5;
   private static final int SELL_ITEM_2_X = 35;
   private static final int BUY_ITEM_X = 68;
   private static final int LABEL_Y = 6;
   private static final int NUMBER_OF_OFFER_BUTTONS = 7;
   private static final int TRADE_BUTTON_X = 5;
   private static final int TRADE_BUTTON_HEIGHT = 20;
   private static final int TRADE_BUTTON_WIDTH = 88;
   private static final int SCROLLER_HEIGHT = 27;
   private static final int SCROLLER_WIDTH = 6;
   private static final int SCROLL_BAR_HEIGHT = 139;
   private static final int SCROLL_BAR_TOP_POS_Y = 18;
   private static final int SCROLL_BAR_START_X = 94;
   private static final Component TRADES_LABEL = Component.translatable("merchant.trades");
   private static final Component DEPRECATED_TOOLTIP = Component.translatable("merchant.deprecated");
   private int shopItem;
   private final MerchantScreen.TradeOfferButton[] tradeOfferButtons = new MerchantScreen.TradeOfferButton[7];
   int scrollOff;
   private boolean isDragging;

   public MerchantScreen(MerchantMenu $$0, Inventory $$1, Component $$2) {
      super($$0, $$1, $$2);
      this.imageWidth = 276;
      this.inventoryLabelX = 107;
   }

   private void postButtonClick() {
      this.menu.setSelectionHint(this.shopItem);
      this.menu.tryMoveItems(this.shopItem);
      this.minecraft.getConnection().send(new ServerboundSelectTradePacket(this.shopItem));
   }

   @Override
   protected void init() {
      super.init();
      int $$0 = (this.width - this.imageWidth) / 2;
      int $$1 = (this.height - this.imageHeight) / 2;
      int $$2 = $$1 + 16 + 2;

      for(int $$3 = 0; $$3 < 7; ++$$3) {
         this.tradeOfferButtons[$$3] = this.addRenderableWidget(new MerchantScreen.TradeOfferButton($$0 + 5, $$2, $$3, $$0x -> {
            if ($$0x instanceof MerchantScreen.TradeOfferButton) {
               this.shopItem = ((MerchantScreen.TradeOfferButton)$$0x).getIndex() + this.scrollOff;
               this.postButtonClick();
            }
         }));
         $$2 += 20;
      }
   }

   @Override
   protected void renderLabels(GuiGraphics $$0, int $$1, int $$2) {
      int $$3 = this.menu.getTraderLevel();
      if ($$3 > 0 && $$3 <= 5 && this.menu.showProgressBar()) {
         Component $$4 = Component.translatable("merchant.title", this.title, Component.translatable("merchant.level." + $$3));
         int $$5 = this.font.width($$4);
         int $$6 = 49 + this.imageWidth / 2 - $$5 / 2;
         $$0.drawString(this.font, $$4, $$6, 6, -12566464, false);
      } else {
         $$0.drawString(this.font, this.title, 49 + this.imageWidth / 2 - this.font.width(this.title) / 2, 6, -12566464, false);
      }

      $$0.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, -12566464, false);
      int $$7 = this.font.width(TRADES_LABEL);
      $$0.drawString(this.font, TRADES_LABEL, 5 - $$7 / 2 + 48, 6, -12566464, false);
   }

   @Override
   protected void renderBg(GuiGraphics $$0, float $$1, int $$2, int $$3) {
      int $$4 = (this.width - this.imageWidth) / 2;
      int $$5 = (this.height - this.imageHeight) / 2;
      $$0.blit(RenderPipelines.GUI_TEXTURED, VILLAGER_LOCATION, $$4, $$5, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 512, 256);
      MerchantOffers $$6 = this.menu.getOffers();
      if (!$$6.isEmpty()) {
         int $$7 = this.shopItem;
         if ($$7 < 0 || $$7 >= $$6.size()) {
            return;
         }

         MerchantOffer $$8 = (MerchantOffer)$$6.get($$7);
         if ($$8.isOutOfStock()) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, OUT_OF_STOCK_SPRITE, this.leftPos + 83 + 99, this.topPos + 35, 28, 21);
         }
      }
   }

   private void renderProgressBar(GuiGraphics $$0, int $$1, int $$2, MerchantOffer $$3) {
      int $$4 = this.menu.getTraderLevel();
      int $$5 = this.menu.getTraderXp();
      if ($$4 < 5) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, EXPERIENCE_BAR_BACKGROUND_SPRITE, $$1 + 136, $$2 + 16, 102, 5);
         int $$6 = VillagerData.getMinXpPerLevel($$4);
         if ($$5 >= $$6 && VillagerData.canLevelUp($$4)) {
            int $$7 = 102;
            float $$8 = 102.0F / (float)(VillagerData.getMaxXpPerLevel($$4) - $$6);
            int $$9 = Math.min(Mth.floor($$8 * (float)($$5 - $$6)), 102);
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, EXPERIENCE_BAR_CURRENT_SPRITE, 102, 5, 0, 0, $$1 + 136, $$2 + 16, $$9, 5);
            int $$10 = this.menu.getFutureTraderXp();
            if ($$10 > 0) {
               int $$11 = Math.min(Mth.floor((float)$$10 * $$8), 102 - $$9);
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, EXPERIENCE_BAR_RESULT_SPRITE, 102, 5, $$9, 0, $$1 + 136 + $$9, $$2 + 16, $$11, 5);
            }
         }
      }
   }

   private void renderScroller(GuiGraphics $$0, int $$1, int $$2, MerchantOffers $$3) {
      int $$4 = $$3.size() + 1 - 7;
      if ($$4 > 1) {
         int $$5 = 139 - (27 + ($$4 - 1) * 139 / $$4);
         int $$6 = 1 + $$5 / $$4 + 139 / $$4;
         int $$7 = 113;
         int $$8 = Math.min(113, this.scrollOff * $$6);
         if (this.scrollOff == $$4 - 1) {
            $$8 = 113;
         }

         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_SPRITE, $$1 + 94, $$2 + 18 + $$8, 6, 27);
      } else {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_DISABLED_SPRITE, $$1 + 94, $$2 + 18, 6, 27);
      }
   }

   @Override
   public void renderContents(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.renderContents($$0, $$1, $$2, $$3);
      MerchantOffers $$4 = this.menu.getOffers();
      if (!$$4.isEmpty()) {
         int $$5 = (this.width - this.imageWidth) / 2;
         int $$6 = (this.height - this.imageHeight) / 2;
         int $$7 = $$6 + 16 + 1;
         int $$8 = $$5 + 5 + 5;
         this.renderScroller($$0, $$5, $$6, $$4);
         int $$9 = 0;

         for(MerchantOffer $$10 : $$4) {
            if (!this.canScroll($$4.size()) || $$9 >= this.scrollOff && $$9 < 7 + this.scrollOff) {
               ItemStack $$11 = $$10.getBaseCostA();
               ItemStack $$12 = $$10.getCostA();
               ItemStack $$13 = $$10.getCostB();
               ItemStack $$14 = $$10.getResult();
               int $$15 = $$7 + 2;
               this.renderAndDecorateCostA($$0, $$12, $$11, $$8, $$15);
               if (!$$13.isEmpty()) {
                  $$0.renderFakeItem($$13, $$5 + 5 + 35, $$15);
                  $$0.renderItemDecorations(this.font, $$13, $$5 + 5 + 35, $$15);
               }

               this.renderButtonArrows($$0, $$10, $$5, $$15);
               $$0.renderFakeItem($$14, $$5 + 5 + 68, $$15);
               $$0.renderItemDecorations(this.font, $$14, $$5 + 5 + 68, $$15);
               $$7 += 20;
               ++$$9;
            } else {
               ++$$9;
            }
         }

         int $$16 = this.shopItem;
         MerchantOffer $$17 = (MerchantOffer)$$4.get($$16);
         if (this.menu.showProgressBar()) {
            this.renderProgressBar($$0, $$5, $$6, $$17);
         }

         if ($$17.isOutOfStock() && this.isHovering(186, 35, 22, 21, (double)$$1, (double)$$2) && this.menu.canRestock()) {
            $$0.setTooltipForNextFrame(this.font, DEPRECATED_TOOLTIP, $$1, $$2);
         }

         for(MerchantScreen.TradeOfferButton $$18 : this.tradeOfferButtons) {
            if ($$18.isHoveredOrFocused()) {
               $$18.renderToolTip($$0, $$1, $$2);
            }

            $$18.visible = $$18.index < this.menu.getOffers().size();
         }
      }

      this.renderTooltip($$0, $$1, $$2);
   }

   private void renderButtonArrows(GuiGraphics $$0, MerchantOffer $$1, int $$2, int $$3) {
      if ($$1.isOutOfStock()) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TRADE_ARROW_OUT_OF_STOCK_SPRITE, $$2 + 5 + 35 + 20, $$3 + 3, 10, 9);
      } else {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TRADE_ARROW_SPRITE, $$2 + 5 + 35 + 20, $$3 + 3, 10, 9);
      }
   }

   private void renderAndDecorateCostA(GuiGraphics $$0, ItemStack $$1, ItemStack $$2, int $$3, int $$4) {
      $$0.renderFakeItem($$1, $$3, $$4);
      if ($$2.getCount() == $$1.getCount()) {
         $$0.renderItemDecorations(this.font, $$1, $$3, $$4);
      } else {
         $$0.renderItemDecorations(this.font, $$2, $$3, $$4, $$2.getCount() == 1 ? "1" : null);
         $$0.renderItemDecorations(this.font, $$1, $$3 + 14, $$4, $$1.getCount() == 1 ? "1" : null);
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, DISCOUNT_STRIKETHRUOGH_SPRITE, $$3 + 7, $$4 + 12, 9, 2);
      }
   }

   private boolean canScroll(int $$0) {
      return $$0 > 7;
   }

   @Override
   public boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      if (super.mouseScrolled($$0, $$1, $$2, $$3)) {
         return true;
      } else {
         int $$4 = this.menu.getOffers().size();
         if (this.canScroll($$4)) {
            int $$5 = $$4 - 7;
            this.scrollOff = Mth.clamp((int)((double)this.scrollOff - $$3), 0, $$5);
         }

         return true;
      }
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent $$0, double $$1, double $$2) {
      int $$3 = this.menu.getOffers().size();
      if (this.isDragging) {
         int $$4 = this.topPos + 18;
         int $$5 = $$4 + 139;
         int $$6 = $$3 - 7;
         float $$7 = ((float)$$0.y() - (float)$$4 - 13.5F) / ((float)($$5 - $$4) - 27.0F);
         $$7 = $$7 * (float)$$6 + 0.5F;
         this.scrollOff = Mth.clamp((int)$$7, 0, $$6);
         return true;
      } else {
         return super.mouseDragged($$0, $$1, $$2);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      this.isDragging = false;
      int $$2 = (this.width - this.imageWidth) / 2;
      int $$3 = (this.height - this.imageHeight) / 2;
      if (this.canScroll(this.menu.getOffers().size())
         && $$0.x() > (double)($$2 + 94)
         && $$0.x() < (double)($$2 + 94 + 6)
         && $$0.y() > (double)($$3 + 18)
         && $$0.y() <= (double)($$3 + 18 + 139 + 1)) {
         this.isDragging = true;
      }

      return super.mouseClicked($$0, $$1);
   }

   class TradeOfferButton extends Button {
      final int index;

      public TradeOfferButton(final int param2, final int param3, final int param4, final Button.OnPress param5) {
         super($$0, $$1, 88, 20, CommonComponents.EMPTY, $$3, DEFAULT_NARRATION);
         this.index = $$2;
         this.visible = false;
      }

      public int getIndex() {
         return this.index;
      }

      public void renderToolTip(GuiGraphics $$0, int $$1, int $$2) {
         if (this.isHovered && MerchantScreen.this.menu.getOffers().size() > this.index + MerchantScreen.this.scrollOff) {
            if ($$1 < this.getX() + 20) {
               ItemStack $$3 = ((MerchantOffer)MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff)).getCostA();
               $$0.setTooltipForNextFrame(MerchantScreen.this.font, $$3, $$1, $$2);
            } else if ($$1 < this.getX() + 50 && $$1 > this.getX() + 30) {
               ItemStack $$4 = ((MerchantOffer)MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff)).getCostB();
               if (!$$4.isEmpty()) {
                  $$0.setTooltipForNextFrame(MerchantScreen.this.font, $$4, $$1, $$2);
               }
            } else if ($$1 > this.getX() + 65) {
               ItemStack $$5 = ((MerchantOffer)MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff)).getResult();
               $$0.setTooltipForNextFrame(MerchantScreen.this.font, $$5, $$1, $$2);
            }
         }
      }
   }
}
