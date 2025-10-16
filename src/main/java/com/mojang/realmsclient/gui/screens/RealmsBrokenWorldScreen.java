package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

public class RealmsBrokenWorldScreen extends RealmsScreen {
   private static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEFAULT_BUTTON_WIDTH = 80;
   private final Screen lastScreen;
   @Nullable
   private RealmsServer serverData;
   private final long serverId;
   private final Component[] message = new Component[]{
      Component.translatable("mco.brokenworld.message.line1"), Component.translatable("mco.brokenworld.message.line2")
   };
   private int leftX;
   private final List<Integer> slotsThatHasBeenDownloaded = Lists.newArrayList();
   private int animTick;

   public RealmsBrokenWorldScreen(Screen $$0, long $$1, boolean $$2) {
      super($$2 ? Component.translatable("mco.brokenworld.minigame.title") : Component.translatable("mco.brokenworld.title"));
      this.lastScreen = $$0;
      this.serverId = $$1;
   }

   @Override
   public void init() {
      this.leftX = this.width / 2 - 150;
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, $$0 -> this.onClose()).bounds((this.width - 150) / 2, row(13) - 5, 150, 20).build());
      if (this.serverData == null) {
         this.fetchServerData(this.serverId);
      } else {
         this.addButtons();
      }
   }

   @Override
   public Component getNarrationMessage() {
      return ComponentUtils.formatList(
         (Collection<? extends Component>)Stream.concat(Stream.of(this.title), Stream.of(this.message)).collect(Collectors.toList()), CommonComponents.SPACE
      );
   }

   private void addButtons() {
      for(Entry<Integer, RealmsSlot> $$0 : this.serverData.slots.entrySet()) {
         int $$1 = $$0.getKey();
         boolean $$2 = $$1 != this.serverData.activeSlot || this.serverData.isMinigameActive();
         Button $$3;
         if ($$2) {
            $$3 = Button.builder(
                  Component.translatable("mco.brokenworld.play"),
                  $$1x -> this.minecraft
                        .setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchSlotTask(this.serverData.id, $$1, this::doSwitchOrReset)))
               )
               .bounds(this.getFramePositionX($$1), row(8), 80, 20)
               .build();
            $$3.active = !((RealmsSlot)this.serverData.slots.get($$1)).options.empty;
         } else {
            $$3 = Button.builder(
                  Component.translatable("mco.brokenworld.download"),
                  $$1x -> this.minecraft
                        .setScreen(
                           RealmsPopups.infoPopupScreen(
                              this, Component.translatable("mco.configure.world.restore.download.question.line1"), $$1xx -> this.downloadWorld($$1)
                           )
                        )
               )
               .bounds(this.getFramePositionX($$1), row(8), 80, 20)
               .build();
         }

         if (this.slotsThatHasBeenDownloaded.contains($$1)) {
            $$3.active = false;
            $$3.setMessage(Component.translatable("mco.brokenworld.downloaded"));
         }

         this.addRenderableWidget($$3);
      }
   }

   @Override
   public void tick() {
      ++this.animTick;
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);

      for(int $$4 = 0; $$4 < this.message.length; ++$$4) {
         $$0.drawCenteredString(this.font, this.message[$$4], this.width / 2, row(-1) + 3 + $$4 * 12, -6250336);
      }

      if (this.serverData != null) {
         for(Entry<Integer, RealmsSlot> $$5 : this.serverData.slots.entrySet()) {
            if (((RealmsSlot)$$5.getValue()).options.templateImage != null && ((RealmsSlot)$$5.getValue()).options.templateId != -1L) {
               this.drawSlotFrame(
                  $$0,
                  this.getFramePositionX($$5.getKey()),
                  row(1) + 5,
                  $$1,
                  $$2,
                  this.serverData.activeSlot == $$5.getKey() && !this.isMinigame(),
                  ((RealmsSlot)$$5.getValue()).options.getSlotName($$5.getKey()),
                  $$5.getKey(),
                  ((RealmsSlot)$$5.getValue()).options.templateId,
                  ((RealmsSlot)$$5.getValue()).options.templateImage,
                  ((RealmsSlot)$$5.getValue()).options.empty
               );
            } else {
               this.drawSlotFrame(
                  $$0,
                  this.getFramePositionX($$5.getKey()),
                  row(1) + 5,
                  $$1,
                  $$2,
                  this.serverData.activeSlot == $$5.getKey() && !this.isMinigame(),
                  ((RealmsSlot)$$5.getValue()).options.getSlotName($$5.getKey()),
                  $$5.getKey(),
                  -1L,
                  null,
                  ((RealmsSlot)$$5.getValue()).options.empty
               );
            }
         }
      }
   }

   private int getFramePositionX(int $$0) {
      return this.leftX + ($$0 - 1) * 110;
   }

   public Screen createErrorScreen(RealmsServiceException $$0) {
      return new RealmsGenericErrorScreen($$0, this.lastScreen);
   }

   private void fetchServerData(long $$0) {
      RealmsUtil.supplyAsync($$1 -> $$1.getOwnRealm($$0), RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't get own world"))
         .thenAcceptAsync($$0x -> {
            this.serverData = $$0x;
            this.addButtons();
         }, this.minecraft);
   }

   public void doSwitchOrReset() {
      new Thread(
            () -> {
               RealmsClient $$0 = RealmsClient.getOrCreate();
               if (this.serverData.state == RealmsServer.State.CLOSED) {
                  this.minecraft
                     .execute(
                        () -> this.minecraft
                              .setScreen(new RealmsLongRunningMcoTaskScreen(this, new OpenServerTask(this.serverData, this, true, this.minecraft)))
                     );
               } else {
                  try {
                     RealmsServer $$1 = $$0.getOwnRealm(this.serverId);
                     this.minecraft.execute(() -> RealmsMainScreen.play($$1, this));
                  } catch (RealmsServiceException var3) {
                     LOGGER.error("Couldn't get own world", var3);
                     this.minecraft.execute(() -> this.minecraft.setScreen(this.createErrorScreen(var3)));
                  }
               }
            }
         )
         .start();
   }

   private void downloadWorld(int $$0) {
      RealmsClient $$1 = RealmsClient.getOrCreate();

      try {
         WorldDownload $$2 = $$1.requestDownloadInfo(this.serverData.id, $$0);
         RealmsDownloadLatestWorldScreen $$3 = new RealmsDownloadLatestWorldScreen(this, $$2, this.serverData.getWorldName($$0), $$1x -> {
            if ($$1x) {
               this.slotsThatHasBeenDownloaded.add($$0);
               this.clearWidgets();
               this.addButtons();
            } else {
               this.minecraft.setScreen(this);
            }
         });
         this.minecraft.setScreen($$3);
      } catch (RealmsServiceException var5) {
         LOGGER.error("Couldn't download world data", var5);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(var5, this));
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private boolean isMinigame() {
      return this.serverData != null && this.serverData.isMinigameActive();
   }

   private void drawSlotFrame(
      GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, boolean $$5, String $$6, int $$7, long $$8, @Nullable String $$9, boolean $$10
   ) {
      ResourceLocation $$11;
      if ($$10) {
         $$11 = RealmsWorldSlotButton.EMPTY_SLOT_LOCATION;
      } else if ($$9 != null && $$8 != -1L) {
         $$11 = RealmsTextureManager.worldTemplate(String.valueOf($$8), $$9);
      } else if ($$7 == 1) {
         $$11 = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_1;
      } else if ($$7 == 2) {
         $$11 = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_2;
      } else if ($$7 == 3) {
         $$11 = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_3;
      } else {
         $$11 = RealmsTextureManager.worldTemplate(String.valueOf(this.serverData.minigameId), this.serverData.minigameImage);
      }

      if ($$5) {
         float $$17 = 0.9F + 0.1F * Mth.cos((float)this.animTick * 0.2F);
         $$0.blit(RenderPipelines.GUI_TEXTURED, $$11, $$1 + 3, $$2 + 3, 0.0F, 0.0F, 74, 74, 74, 74, 74, 74, ARGB.colorFromFloat(1.0F, $$17, $$17, $$17));
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME_SPRITE, $$1, $$2, 80, 80);
      } else {
         int $$18 = ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F);
         $$0.blit(RenderPipelines.GUI_TEXTURED, $$11, $$1 + 3, $$2 + 3, 0.0F, 0.0F, 74, 74, 74, 74, 74, 74, $$18);
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_FRAME_SPRITE, $$1, $$2, 80, 80, $$18);
      }

      $$0.drawCenteredString(this.font, $$6, $$1 + 40, $$2 + 66, -1);
   }
}
