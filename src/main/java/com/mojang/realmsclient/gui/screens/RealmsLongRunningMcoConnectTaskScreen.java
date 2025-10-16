package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.dto.RealmsJoinInformation;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.util.task.LongRunningTask;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class RealmsLongRunningMcoConnectTaskScreen extends RealmsLongRunningMcoTaskScreen {
   private final LongRunningTask task;
   private final RealmsJoinInformation serverAddress;
   private final LinearLayout footer = LinearLayout.vertical();

   public RealmsLongRunningMcoConnectTaskScreen(Screen $$0, RealmsJoinInformation $$1, LongRunningTask $$2) {
      super($$0, $$2);
      this.task = $$2;
      this.serverAddress = $$1;
   }

   @Override
   public void init() {
      super.init();
      if (this.serverAddress.regionData() != null && this.serverAddress.regionData().region() != null) {
         LinearLayout $$0 = LinearLayout.horizontal().spacing(10);
         StringWidget $$1 = new StringWidget(
            Component.translatable("mco.connect.region", Component.translatable(this.serverAddress.regionData().region().translationKey)), this.font
         );
         $$0.addChild($$1);
         ResourceLocation $$2 = this.serverAddress.regionData().serviceQuality() != null
            ? this.serverAddress.regionData().serviceQuality().getIcon()
            : ServiceQuality.UNKNOWN.getIcon();
         $$0.addChild(ImageWidget.sprite(10, 8, $$2), LayoutSettings::alignVerticallyTop);
         this.footer.addChild($$0, $$0x -> $$0x.paddingTop(40));
         this.footer.visitWidgets($$1x -> {
         });
         this.repositionElements();
      }
   }

   @Override
   protected void repositionElements() {
      super.repositionElements();
      int $$0 = this.layout.getY() + this.layout.getHeight();
      ScreenRectangle $$1 = new ScreenRectangle(0, $$0, this.width, this.height - $$0);
      this.footer.arrangeElements();
      FrameLayout.alignInRectangle(this.footer, $$1, 0.5F, 0.0F);
   }

   @Override
   public void tick() {
      super.tick();
      this.task.tick();
   }

   @Override
   protected void cancel() {
      this.task.abortTask();
      super.cancel();
   }
}
