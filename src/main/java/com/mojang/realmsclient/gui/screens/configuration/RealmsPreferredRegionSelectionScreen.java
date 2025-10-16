package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.ServiceQuality;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class RealmsPreferredRegionSelectionScreen extends Screen {
   private static final Component REGION_SELECTION_LABEL = Component.translatable("mco.configure.world.region_preference.title");
   private static final int SPACING = 8;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Screen parent;
   private final BiConsumer<RegionSelectionPreference, RealmsRegion> applySettings;
   final Map<RealmsRegion, ServiceQuality> regionServiceQuality;
   @Nullable
   private RealmsPreferredRegionSelectionScreen.RegionSelectionList list;
   RealmsSettingsTab.RegionSelection selection;
   @Nullable
   private Button doneButton;

   public RealmsPreferredRegionSelectionScreen(
      Screen $$0, BiConsumer<RegionSelectionPreference, RealmsRegion> $$1, Map<RealmsRegion, ServiceQuality> $$2, RealmsSettingsTab.RegionSelection $$3
   ) {
      super(REGION_SELECTION_LABEL);
      this.parent = $$0;
      this.applySettings = $$1;
      this.regionServiceQuality = $$2;
      this.selection = $$3;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @Override
   protected void init() {
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.getTitle(), this.font));
      this.list = this.layout.addToContents(new RealmsPreferredRegionSelectionScreen.RegionSelectionList());
      LinearLayout $$1 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.doneButton = $$1.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> {
         this.applySettings.accept(this.selection.preference(), this.selection.region());
         this.onClose();
      }).build());
      $$1.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onClose()).build());
      this.list
         .setSelected(
            (RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry)this.list
               .children()
               .stream()
               .filter($$0x -> Objects.equals($$0x.regionSelection, this.selection))
               .findFirst()
               .orElse(null)
         );
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      this.list.updateSize(this.width, this.layout);
   }

   void updateButtonValidity() {
      this.doneButton.active = this.list.getSelected() != null;
   }

   class RegionSelectionList extends ObjectSelectionList<RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry> {
      RegionSelectionList() {
         super(
            RealmsPreferredRegionSelectionScreen.this.minecraft,
            RealmsPreferredRegionSelectionScreen.this.width,
            RealmsPreferredRegionSelectionScreen.this.height - 77,
            40,
            16
         );
         this.addEntry(new RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry(RegionSelectionPreference.AUTOMATIC_PLAYER, null));
         this.addEntry(new RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry(RegionSelectionPreference.AUTOMATIC_OWNER, null));
         RealmsPreferredRegionSelectionScreen.this.regionServiceQuality
            .keySet()
            .stream()
            .map($$0 -> new RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry(RegionSelectionPreference.MANUAL, $$0))
            .forEach($$1 -> this.addEntry($$1));
      }

      public void setSelected(@Nullable RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry $$0) {
         super.setSelected($$0);
         if ($$0 != null) {
            RealmsPreferredRegionSelectionScreen.this.selection = $$0.regionSelection;
         }

         RealmsPreferredRegionSelectionScreen.this.updateButtonValidity();
      }

      class Entry extends ObjectSelectionList.Entry<RealmsPreferredRegionSelectionScreen.RegionSelectionList.Entry> {
         final RealmsSettingsTab.RegionSelection regionSelection;
         private final Component name;

         public Entry(final RegionSelectionPreference param2, @Nullable final RealmsRegion param3) {
            this(new RealmsSettingsTab.RegionSelection($$0, $$1));
         }

         public Entry(final RealmsSettingsTab.RegionSelection param2) {
            this.regionSelection = $$0;
            if ($$0.preference() == RegionSelectionPreference.MANUAL) {
               if ($$0.region() != null) {
                  this.name = Component.translatable($$0.region().translationKey);
               } else {
                  this.name = Component.empty();
               }
            } else {
               this.name = Component.translatable($$0.preference().translationKey);
            }
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.name);
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            $$0.drawString(RealmsPreferredRegionSelectionScreen.this.font, this.name, this.getContentX() + 5, this.getContentY() + 2, -1);
            if (this.regionSelection.region() != null
               && RealmsPreferredRegionSelectionScreen.this.regionServiceQuality.containsKey(this.regionSelection.region())) {
               ServiceQuality $$5 = (ServiceQuality)RealmsPreferredRegionSelectionScreen.this.regionServiceQuality
                  .getOrDefault(this.regionSelection.region(), ServiceQuality.UNKNOWN);
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$5.getIcon(), this.getContentRight() - 18, this.getContentY() + 2, 10, 8);
            }
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            RegionSelectionList.this.setSelected(this);
            return super.mouseClicked($$0, $$1);
         }
      }
   }
}
