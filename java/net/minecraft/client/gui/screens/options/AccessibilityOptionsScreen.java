package net.minecraft.client.gui.screens.options;

import java.util.Arrays;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;
import net.minecraft.world.flag.FeatureFlags;

public class AccessibilityOptionsScreen extends OptionsSubScreen {
   public static final Component TITLE = Component.translatable("options.accessibility.title");

   private static OptionInstance<?>[] options(Options $$0) {
      return new OptionInstance[]{
         $$0.narrator(),
         $$0.showSubtitles(),
         $$0.highContrast(),
         $$0.menuBackgroundBlurriness(),
         $$0.textBackgroundOpacity(),
         $$0.backgroundForChatOnly(),
         $$0.chatOpacity(),
         $$0.chatLineSpacing(),
         $$0.chatDelay(),
         $$0.notificationDisplayTime(),
         $$0.bobView(),
         $$0.screenEffectScale(),
         $$0.fovEffectScale(),
         $$0.darknessEffectScale(),
         $$0.damageTiltStrength(),
         $$0.glintSpeed(),
         $$0.glintStrength(),
         $$0.hideLightningFlash(),
         $$0.darkMojangStudiosBackground(),
         $$0.panoramaSpeed(),
         $$0.hideSplashTexts(),
         $$0.narratorHotkey(),
         $$0.rotateWithMinecart(),
         $$0.highContrastBlockOutline()
      };
   }

   public AccessibilityOptionsScreen(Screen $$0, Options $$1) {
      super($$0, $$1, TITLE);
   }

   @Override
   protected void init() {
      super.init();
      AbstractWidget $$0 = this.list.findOption(this.options.highContrast());
      if ($$0 != null && !this.minecraft.getResourcePackRepository().getAvailableIds().contains("high_contrast")) {
         $$0.active = false;
         $$0.setTooltip(Tooltip.create(Component.translatable("options.accessibility.high_contrast.error.tooltip")));
      }

      AbstractWidget $$1 = this.list.findOption(this.options.rotateWithMinecart());
      if ($$1 != null) {
         $$1.active = this.isMinecartOptionEnabled();
      }
   }

   @Override
   protected void addOptions() {
      OptionInstance<?>[] $$0 = options(this.options);
      Button $$1 = Button.builder(OptionsScreen.CONTROLS, $$0x -> this.minecraft.setScreen(new ControlsScreen(this, this.options))).build();
      OptionInstance<?> $$2 = $$0[0];
      this.list.addSmall($$2.createButton(this.options), $$1);
      this.list.addSmall((OptionInstance<?>[])Arrays.stream($$0).filter($$1x -> $$1x != $$2).toArray($$0x -> new OptionInstance[$$0x]));
   }

   @Override
   protected void addFooter() {
      LinearLayout $$0 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$0.addChild(
         Button.builder(Component.translatable("options.accessibility.link"), ConfirmLinkScreen.confirmLink(this, CommonLinks.ACCESSIBILITY_HELP)).build()
      );
      $$0.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.minecraft.setScreen(this.lastScreen)).build());
   }

   @Override
   protected boolean panoramaShouldSpin() {
      return !(this.lastScreen instanceof AccessibilityOnboardingScreen);
   }

   private boolean isMinecartOptionEnabled() {
      return this.minecraft.level != null && this.minecraft.level.enabledFeatures().contains(FeatureFlags.MINECART_IMPROVEMENTS);
   }
}
