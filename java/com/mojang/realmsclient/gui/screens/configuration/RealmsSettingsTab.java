package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.RegionSelectionPreferenceDto;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class RealmsSettingsTab extends GridLayoutTab implements RealmsConfigurationTab {
   private static final int COMPONENT_WIDTH = 212;
   private static final int EXTRA_SPACING = 2;
   private static final int DEFAULT_SPACING = 6;
   static final Component TITLE = Component.translatable("mco.configure.world.settings.title");
   private static final Component NAME_LABEL = Component.translatable("mco.configure.world.name");
   private static final Component DESCRIPTION_LABEL = Component.translatable("mco.configure.world.description");
   private static final Component REGION_PREFERENCE_LABEL = Component.translatable("mco.configure.world.region_preference");
   private final RealmsConfigureWorldScreen configurationScreen;
   private final Minecraft minecraft;
   private RealmsServer serverData;
   private final Map<RealmsRegion, ServiceQuality> regionServiceQuality;
   final Button closeOpenButton;
   private EditBox descEdit;
   private EditBox nameEdit;
   private final StringWidget selectedRegionStringWidget;
   private final ImageWidget selectedRegionImageWidget;
   private RealmsSettingsTab.RegionSelection preferredRegionSelection;

   RealmsSettingsTab(RealmsConfigureWorldScreen $$0, Minecraft $$1, RealmsServer $$2, Map<RealmsRegion, ServiceQuality> $$3) {
      super(TITLE);
      this.configurationScreen = $$0;
      this.minecraft = $$1;
      this.serverData = $$2;
      this.regionServiceQuality = $$3;
      GridLayout.RowHelper $$4 = this.layout.rowSpacing(6).createRowHelper(1);
      $$4.addChild(new StringWidget(NAME_LABEL, $$0.getFont()));
      this.nameEdit = new EditBox($$1.font, 0, 0, 212, 20, Component.translatable("mco.configure.world.name"));
      this.nameEdit.setMaxLength(32);
      $$4.addChild(this.nameEdit);
      $$4.addChild(SpacerElement.height(2));
      $$4.addChild(new StringWidget(DESCRIPTION_LABEL, $$0.getFont()));
      this.descEdit = new EditBox($$1.font, 0, 0, 212, 20, Component.translatable("mco.configure.world.description"));
      this.descEdit.setMaxLength(32);
      $$4.addChild(this.descEdit);
      $$4.addChild(SpacerElement.height(2));
      $$4.addChild(new StringWidget(REGION_PREFERENCE_LABEL, $$0.getFont()));
      EqualSpacingLayout $$5 = new EqualSpacingLayout(0, 0, 212, 9, EqualSpacingLayout.Orientation.HORIZONTAL);
      this.selectedRegionStringWidget = $$5.addChild(new StringWidget(192, 9, Component.empty(), $$0.getFont()));
      this.selectedRegionImageWidget = $$5.addChild(ImageWidget.sprite(10, 8, ServiceQuality.UNKNOWN.getIcon()));
      $$4.addChild($$5);
      $$4.addChild(
         Button.builder(Component.translatable("mco.configure.world.buttons.region_preference"), $$0x -> this.openPreferenceSelector())
            .bounds(0, 0, 212, 20)
            .build()
      );
      $$4.addChild(SpacerElement.height(2));
      this.closeOpenButton = $$4.addChild(
         Button.builder(
               Component.empty(),
               $$3x -> {
                  if ($$2.state == RealmsServer.State.OPEN) {
                     $$1.setScreen(
                        RealmsPopups.customPopupScreen(
                           $$0,
                           Component.translatable("mco.configure.world.close.question.title"),
                           Component.translatable("mco.configure.world.close.question.line1"),
                           $$1xx -> {
                              this.save();
                              $$0.closeTheWorld();
                           }
                        )
                     );
                  } else {
                     this.save();
                     $$0.openTheWorld(false);
                  }
               }
            )
            .bounds(0, 0, 212, 20)
            .build()
      );
      this.closeOpenButton.active = false;
      this.updateData($$2);
   }

   private static MutableComponent getTranslatableFromPreference(RealmsSettingsTab.RegionSelection $$0) {
      return ($$0.preference().equals(RegionSelectionPreference.MANUAL) && $$0.region() != null
            ? Component.translatable($$0.region().translationKey)
            : Component.translatable($$0.preference().translationKey))
         .withStyle(ChatFormatting.GRAY);
   }

   private static ResourceLocation getServiceQualityIcon(RealmsSettingsTab.RegionSelection $$0, Map<RealmsRegion, ServiceQuality> $$1) {
      if ($$0.region() != null && $$1.containsKey($$0.region())) {
         ServiceQuality $$2 = (ServiceQuality)$$1.getOrDefault($$0.region(), ServiceQuality.UNKNOWN);
         return $$2.getIcon();
      } else {
         return ServiceQuality.UNKNOWN.getIcon();
      }
   }

   private void openPreferenceSelector() {
      this.minecraft
         .setScreen(
            new RealmsPreferredRegionSelectionScreen(
               this.configurationScreen, this::applyRegionPreferenceSelection, this.regionServiceQuality, this.preferredRegionSelection
            )
         );
   }

   private void applyRegionPreferenceSelection(RegionSelectionPreference $$0, RealmsRegion $$1) {
      this.preferredRegionSelection = new RealmsSettingsTab.RegionSelection($$0, $$1);
      this.updateRegionPreferenceValues();
   }

   private void updateRegionPreferenceValues() {
      this.selectedRegionStringWidget.setMessage(getTranslatableFromPreference(this.preferredRegionSelection));
      this.selectedRegionImageWidget.updateResource(getServiceQualityIcon(this.preferredRegionSelection, this.regionServiceQuality));
      this.selectedRegionImageWidget.visible = this.preferredRegionSelection.preference == RegionSelectionPreference.MANUAL;
   }

   @Override
   public void onSelected(RealmsServer $$0) {
      this.updateData($$0);
   }

   @Override
   public void updateData(RealmsServer $$0) {
      this.serverData = $$0;
      if ($$0.regionSelectionPreference == null) {
         $$0.regionSelectionPreference = RegionSelectionPreferenceDto.DEFAULT;
      }

      if ($$0.regionSelectionPreference.regionSelectionPreference == RegionSelectionPreference.MANUAL && $$0.regionSelectionPreference.preferredRegion == null
         )
       {
         Optional<RealmsRegion> $$1 = this.regionServiceQuality.keySet().stream().findFirst();
         $$1.ifPresent($$1 -> $$0.regionSelectionPreference.preferredRegion = $$1);
      }

      String $$2 = $$0.state == RealmsServer.State.OPEN ? "mco.configure.world.buttons.close" : "mco.configure.world.buttons.open";
      this.closeOpenButton.setMessage(Component.translatable($$2));
      this.closeOpenButton.active = true;
      this.preferredRegionSelection = new RealmsSettingsTab.RegionSelection(
         $$0.regionSelectionPreference.regionSelectionPreference, $$0.regionSelectionPreference.preferredRegion
      );
      this.nameEdit.setValue((String)Objects.requireNonNullElse($$0.getName(), ""));
      this.descEdit.setValue($$0.getDescription());
      this.updateRegionPreferenceValues();
   }

   @Override
   public void onDeselected(RealmsServer $$0) {
      this.save();
   }

   public void save() {
      if (this.serverData.regionSelectionPreference == null
         || !Objects.equals(this.nameEdit.getValue(), this.serverData.name)
         || !Objects.equals(this.descEdit.getValue(), this.serverData.motd)
         || this.preferredRegionSelection.preference() != this.serverData.regionSelectionPreference.regionSelectionPreference
         || this.preferredRegionSelection.region() != this.serverData.regionSelectionPreference.preferredRegion) {
         this.configurationScreen
            .saveSettings(
               this.nameEdit.getValue(), this.descEdit.getValue(), this.preferredRegionSelection.preference(), this.preferredRegionSelection.region()
            );
      }
   }

   public static record RegionSelection(RegionSelectionPreference preference, @Nullable RealmsRegion region) {
      final RegionSelectionPreference preference;
   }
}
