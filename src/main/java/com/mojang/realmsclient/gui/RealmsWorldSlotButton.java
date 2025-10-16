package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.util.RealmsTextureManager;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

public class RealmsWorldSlotButton extends Button {
   private static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   public static final ResourceLocation EMPTY_SLOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/empty_frame.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_1 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_0.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_2 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_2.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_3 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_3.png");
   private static final Component SWITCH_TO_MINIGAME_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.minigame");
   private static final Component SWITCH_TO_WORLD_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip");
   static final Component MINIGAME = Component.translatable("mco.worldSlot.minigame");
   private static final int WORLD_NAME_MAX_WIDTH = 64;
   private static final String DOTS = "...";
   private final int slotIndex;
   private RealmsWorldSlotButton.State state;

   public RealmsWorldSlotButton(int $$0, int $$1, int $$2, int $$3, int $$4, RealmsServer $$5, Button.OnPress $$6) {
      super($$0, $$1, $$2, $$3, CommonComponents.EMPTY, $$6, DEFAULT_NARRATION);
      this.slotIndex = $$4;
      this.state = this.setServerData($$5);
   }

   public RealmsWorldSlotButton.State getState() {
      return this.state;
   }

   public RealmsWorldSlotButton.State setServerData(RealmsServer $$0) {
      this.state = new RealmsWorldSlotButton.State($$0, this.slotIndex);
      this.setTooltipAndNarration(this.state, $$0.minigameName);
      return this.state;
   }

   private void setTooltipAndNarration(RealmsWorldSlotButton.State $$0, @Nullable String $$1) {
      Component $$2 = switch($$0.action.ordinal()) {
         case 1 -> $$0.minigame ? SWITCH_TO_MINIGAME_SLOT_TOOLTIP : SWITCH_TO_WORLD_SLOT_TOOLTIP;
         default -> null;
      };
      if ($$2 != null) {
         this.setTooltip(Tooltip.create($$2));
      }

      MutableComponent $$3 = Component.literal($$0.slotName);
      if ($$0.minigame && $$1 != null) {
         $$3 = $$3.append(CommonComponents.SPACE).append($$1);
      }

      this.setMessage($$3);
   }

   static RealmsWorldSlotButton.Action getAction(boolean $$0, boolean $$1, boolean $$2) {
      return $$0 || $$1 && $$2 ? RealmsWorldSlotButton.Action.NOTHING : RealmsWorldSlotButton.Action.SWITCH_SLOT;
   }

   @Override
   public boolean isActive() {
      return this.state.action != RealmsWorldSlotButton.Action.NOTHING && super.isActive();
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      int $$4 = this.getX();
      int $$5 = this.getY();
      boolean $$6 = this.isHoveredOrFocused();
      ResourceLocation $$7;
      if (this.state.minigame) {
         $$7 = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
      } else if (this.state.empty) {
         $$7 = EMPTY_SLOT_LOCATION;
      } else if (this.state.image != null && this.state.imageId != -1L) {
         $$7 = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
      } else if (this.slotIndex == 1) {
         $$7 = DEFAULT_WORLD_SLOT_1;
      } else if (this.slotIndex == 2) {
         $$7 = DEFAULT_WORLD_SLOT_2;
      } else if (this.slotIndex == 3) {
         $$7 = DEFAULT_WORLD_SLOT_3;
      } else {
         $$7 = EMPTY_SLOT_LOCATION;
      }

      int $$14 = -1;
      if (!this.state.activeSlot) {
         $$14 = ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F);
      }

      $$0.blit(RenderPipelines.GUI_TEXTURED, $$7, $$4 + 1, $$5 + 1, 0.0F, 0.0F, this.width - 2, this.height - 2, 74, 74, 74, 74, $$14);
      if ($$6 && this.state.action != RealmsWorldSlotButton.Action.NOTHING) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME_SPRITE, $$4, $$5, this.width, this.height);
      } else if (this.state.activeSlot) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME_SPRITE, $$4, $$5, this.width, this.height, ARGB.colorFromFloat(1.0F, 0.8F, 0.8F, 0.8F));
      } else {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME_SPRITE, $$4, $$5, this.width, this.height, ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F));
      }

      if (this.state.hardcore) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, RealmsMainScreen.HARDCORE_MODE_SPRITE, $$4 + 3, $$5 + 4, 9, 8);
      }

      Font $$15 = Minecraft.getInstance().font;
      String $$16 = this.state.slotName;
      if ($$15.width($$16) > 64) {
         $$16 = $$15.plainSubstrByWidth($$16, 64 - $$15.width("...")) + "...";
      }

      $$0.drawCenteredString($$15, $$16, $$4 + this.width / 2, $$5 + this.height - 14, -1);
      if (this.state.activeSlot) {
         $$0.drawCenteredString(
            $$15,
            RealmsMainScreen.getVersionComponent(this.state.slotVersion, this.state.compatibility.isCompatible()),
            $$4 + this.width / 2,
            $$5 + this.height + 2,
            -1
         );
      }
   }

   public static enum Action {
      NOTHING,
      SWITCH_SLOT;
   }

   public static class State {
      final String slotName;
      final String slotVersion;
      final RealmsServer.Compatibility compatibility;
      final long imageId;
      @Nullable
      final String image;
      public final boolean empty;
      public final boolean minigame;
      public final RealmsWorldSlotButton.Action action;
      public final boolean hardcore;
      public final boolean activeSlot;

      public State(RealmsServer $$0, int $$1) {
         this.minigame = $$1 == 4;
         if (this.minigame) {
            this.slotName = RealmsWorldSlotButton.MINIGAME.getString();
            this.imageId = (long)$$0.minigameId;
            this.image = $$0.minigameImage;
            this.empty = $$0.minigameId == -1;
            this.slotVersion = "";
            this.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
            this.hardcore = false;
            this.activeSlot = $$0.isMinigameActive();
         } else {
            RealmsSlot $$2 = (RealmsSlot)$$0.slots.get($$1);
            this.slotName = $$2.options.getSlotName($$1);
            this.imageId = $$2.options.templateId;
            this.image = $$2.options.templateImage;
            this.empty = $$2.options.empty;
            this.slotVersion = $$2.options.version;
            this.compatibility = $$2.options.compatibility;
            this.hardcore = $$2.isHardcore();
            this.activeSlot = $$0.activeSlot == $$1 && !$$0.isMinigameActive();
         }

         this.action = RealmsWorldSlotButton.getAction(this.activeSlot, this.empty, $$0.expired);
      }
   }
}
