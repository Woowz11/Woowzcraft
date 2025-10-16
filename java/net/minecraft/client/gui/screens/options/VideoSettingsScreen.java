package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class VideoSettingsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.videoTitle");
   private static final Component FABULOUS = Component.translatable("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC);
   private static final Component WARNING_MESSAGE = Component.translatable("options.graphics.warning.message", FABULOUS, FABULOUS);
   private static final Component WARNING_TITLE = Component.translatable("options.graphics.warning.title").withStyle(ChatFormatting.RED);
   private static final Component BUTTON_ACCEPT = Component.translatable("options.graphics.warning.accept");
   private static final Component BUTTON_CANCEL = Component.translatable("options.graphics.warning.cancel");
   private final GpuWarnlistManager gpuWarnlistManager;
   private final int oldMipmaps;

   private static OptionInstance<?>[] options(Options $$0) {
      return new OptionInstance[]{
         $$0.graphicsMode(),
         $$0.renderDistance(),
         $$0.prioritizeChunkUpdates(),
         $$0.simulationDistance(),
         $$0.ambientOcclusion(),
         $$0.framerateLimit(),
         $$0.enableVsync(),
         $$0.inactivityFpsLimit(),
         $$0.guiScale(),
         $$0.attackIndicator(),
         $$0.gamma(),
         $$0.cloudStatus(),
         $$0.fullscreen(),
         $$0.particles(),
         $$0.mipmapLevels(),
         $$0.entityShadows(),
         $$0.screenEffectScale(),
         $$0.entityDistanceScaling(),
         $$0.fovEffectScale(),
         $$0.showAutosaveIndicator(),
         $$0.glintSpeed(),
         $$0.glintStrength(),
         $$0.menuBackgroundBlurriness(),
         $$0.bobView(),
         $$0.cloudRange()
      };
   }

   public VideoSettingsScreen(Screen $$0, Minecraft $$1, Options $$2) {
      super($$0, $$2, TITLE);
      this.gpuWarnlistManager = $$1.getGpuWarnlistManager();
      this.gpuWarnlistManager.resetWarnings();
      if ($$2.graphicsMode().get() == GraphicsStatus.FABULOUS) {
         this.gpuWarnlistManager.dismissWarning();
      }

      this.oldMipmaps = $$2.mipmapLevels().get();
   }

   @Override
   protected void addOptions() {
      int $$0 = -1;
      Window $$1 = this.minecraft.getWindow();
      Monitor $$2 = $$1.findBestMonitor();
      int $$3;
      if ($$2 == null) {
         $$3 = -1;
      } else {
         Optional<VideoMode> $$4 = $$1.getPreferredFullscreenVideoMode();
         $$3 = $$4.map($$2::getVideoModeIndex).orElse(-1);
      }

      OptionInstance<Integer> $$6 = new OptionInstance(
         "options.fullscreen.resolution",
         OptionInstance.noTooltip(),
         ($$1x, $$2x) -> {
            if ($$2 == null) {
               return Component.translatable("options.fullscreen.unavailable");
            } else if ($$2x == -1) {
               return Options.genericValueLabel($$1x, Component.translatable("options.fullscreen.current"));
            } else {
               VideoMode $$3 = $$2.getMode($$2x);
               return Options.genericValueLabel(
                  $$1x,
                  Component.translatable(
                     "options.fullscreen.entry",
                     $$3.getWidth(),
                     $$3.getHeight(),
                     $$3.getRefreshRate(),
                     $$3.getRedBits() + $$3.getGreenBits() + $$3.getBlueBits()
                  )
               );
            }
         },
         new OptionInstance.IntRange(-1, $$2 != null ? $$2.getModeCount() - 1 : -1),
         $$3,
         $$2x -> {
            if ($$2 != null) {
               $$1.setPreferredFullscreenVideoMode($$2x == -1 ? Optional.empty() : Optional.of($$2.getMode($$2x)));
            }
         }
      );
      this.list.addBig($$6);
      this.list.addBig(this.options.biomeBlendRadius());
      this.list.addSmall(options(this.options));
   }

   @Override
   public void onClose() {
      this.minecraft.getWindow().changeFullscreenVideoMode();
      super.onClose();
   }

   @Override
   public void removed() {
      if (this.options.mipmapLevels().get() != this.oldMipmaps) {
         this.minecraft.updateMaxMipLevel(this.options.mipmapLevels().get());
         this.minecraft.delayTextureReload();
      }

      super.removed();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      if (super.mouseClicked($$0, $$1)) {
         if (this.gpuWarnlistManager.isShowingWarning()) {
            List<Component> $$2 = Lists.<Component>newArrayList(WARNING_MESSAGE, CommonComponents.NEW_LINE);
            String $$3 = this.gpuWarnlistManager.getRendererWarnings();
            if ($$3 != null) {
               $$2.add(CommonComponents.NEW_LINE);
               $$2.add(Component.translatable("options.graphics.warning.renderer", $$3).withStyle(ChatFormatting.GRAY));
            }

            String $$4 = this.gpuWarnlistManager.getVendorWarnings();
            if ($$4 != null) {
               $$2.add(CommonComponents.NEW_LINE);
               $$2.add(Component.translatable("options.graphics.warning.vendor", $$4).withStyle(ChatFormatting.GRAY));
            }

            String $$5 = this.gpuWarnlistManager.getVersionWarnings();
            if ($$5 != null) {
               $$2.add(CommonComponents.NEW_LINE);
               $$2.add(Component.translatable("options.graphics.warning.version", $$5).withStyle(ChatFormatting.GRAY));
            }

            this.minecraft
               .setScreen(
                  new UnsupportedGraphicsWarningScreen(
                     WARNING_TITLE, $$2, ImmutableList.of(new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_ACCEPT, $$0x -> {
                        this.options.graphicsMode().set(GraphicsStatus.FABULOUS);
                        Minecraft.getInstance().levelRenderer.allChanged();
                        this.gpuWarnlistManager.dismissWarning();
                        this.minecraft.setScreen(this);
                     }), new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_CANCEL, $$0x -> {
                        this.gpuWarnlistManager.dismissWarningAndSkipFabulous();
                        this.minecraft.setScreen(this);
                     }))
                  )
               );
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      if (this.minecraft.hasControlDown()) {
         OptionInstance<Integer> $$4 = this.options.guiScale();
         OptionInstance.ValueSet $$6 = $$4.values();
         if ($$6 instanceof OptionInstance.ClampingLazyMaxIntRange $$5) {
            int $$6x = $$4.get();
            int $$7 = $$6x == 0 ? $$5.maxInclusive() + 1 : $$6x;
            int $$8 = $$7 + (int)Math.signum($$3);
            if ($$8 != 0 && $$8 <= $$5.maxInclusive() && $$8 >= $$5.minInclusive()) {
               CycleButton<Integer> $$9 = (CycleButton)this.list.findOption($$4);
               if ($$9 != null) {
                  $$4.set($$8);
                  $$9.setValue($$8);
                  this.list.setScrollAmount(0.0);
                  return true;
               }
            }
         }

         return false;
      } else {
         return super.mouseScrolled($$0, $$1, $$2, $$3);
      }
   }

   public void updateFullscreenButton(boolean $$0) {
      if (this.list != null) {
         AbstractWidget $$1 = this.list.findOption(this.options.fullscreen());
         if ($$1 != null) {
            CycleButton<Boolean> $$2 = (CycleButton)$$1;
            $$2.setValue($$0);
         }
      }
   }
}
