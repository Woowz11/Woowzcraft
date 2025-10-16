package net.minecraft.client.gui.screens;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

public class CreateFlatWorldScreen extends Screen {
   private static final Component TITLE = Component.translatable("createWorld.customize.flat.title");
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   private static final int SLOT_BG_SIZE = 18;
   private static final int SLOT_STAT_HEIGHT = 20;
   private static final int SLOT_BG_X = 1;
   private static final int SLOT_BG_Y = 1;
   private static final int SLOT_FG_X = 2;
   private static final int SLOT_FG_Y = 2;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 64);
   protected final CreateWorldScreen parent;
   private final Consumer<FlatLevelGeneratorSettings> applySettings;
   FlatLevelGeneratorSettings generator;
   @Nullable
   private CreateFlatWorldScreen.DetailsList list;
   @Nullable
   private Button deleteLayerButton;

   public CreateFlatWorldScreen(CreateWorldScreen $$0, Consumer<FlatLevelGeneratorSettings> $$1, FlatLevelGeneratorSettings $$2) {
      super(TITLE);
      this.parent = $$0;
      this.applySettings = $$1;
      this.generator = $$2;
   }

   public FlatLevelGeneratorSettings settings() {
      return this.generator;
   }

   public void setConfig(FlatLevelGeneratorSettings $$0) {
      this.generator = $$0;
      if (this.list != null) {
         this.list.resetRows();
         this.updateButtonValidity();
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.list = this.layout.addToContents(new CreateFlatWorldScreen.DetailsList());
      LinearLayout $$0 = this.layout.addToFooter(LinearLayout.vertical().spacing(4));
      $$0.defaultCellSetting().alignVerticallyMiddle();
      LinearLayout $$1 = $$0.addChild(LinearLayout.horizontal().spacing(8));
      LinearLayout $$2 = $$0.addChild(LinearLayout.horizontal().spacing(8));
      this.deleteLayerButton = $$1.addChild(Button.builder(Component.translatable("createWorld.customize.flat.removeLayer"), $$0x -> {
         if (this.list != null) {
            AbstractSelectionList.Entry $$1xx = this.list.getSelected();
            if ($$1xx instanceof CreateFlatWorldScreen.DetailsList.LayerEntry $$2xx) {
               this.list.deleteLayer($$2xx);
            }
         }
      }).build());
      $$1.addChild(Button.builder(Component.translatable("createWorld.customize.presets"), $$0x -> {
         this.minecraft.setScreen(new PresetFlatWorldScreen(this));
         this.generator.updateLayers();
         this.updateButtonValidity();
      }).build());
      $$2.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> {
         this.applySettings.accept(this.generator);
         this.onClose();
         this.generator.updateLayers();
      }).build());
      $$2.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> {
         this.onClose();
         this.generator.updateLayers();
      }).build());
      this.generator.updateLayers();
      this.updateButtonValidity();
      this.layout.visitWidgets(this::addRenderableWidget);
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }

      this.layout.arrangeElements();
   }

   void updateButtonValidity() {
      if (this.deleteLayerButton != null) {
         this.deleteLayerButton.active = this.hasValidSelection();
      }
   }

   private boolean hasValidSelection() {
      return this.list != null && this.list.getSelected() instanceof CreateFlatWorldScreen.DetailsList.LayerEntry;
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   class DetailsList extends ObjectSelectionList<CreateFlatWorldScreen.DetailsList.Entry> {
      static final Component LAYER_MATERIAL_TITLE = Component.translatable("createWorld.customize.flat.tile").withStyle(ChatFormatting.UNDERLINE);
      static final Component HEIGHT_TITLE = Component.translatable("createWorld.customize.flat.height").withStyle(ChatFormatting.UNDERLINE);

      public DetailsList() {
         super(CreateFlatWorldScreen.this.minecraft, CreateFlatWorldScreen.this.width, CreateFlatWorldScreen.this.height - 103, 43, 24);
         this.populateList();
      }

      private void populateList() {
         this.addEntry(new CreateFlatWorldScreen.DetailsList.HeaderEntry(CreateFlatWorldScreen.this.font), (int)(9.0 * 1.5));
         List<FlatLayerInfo> $$0 = CreateFlatWorldScreen.this.generator.getLayersInfo().reversed();

         for(int $$1 = 0; $$1 < $$0.size(); ++$$1) {
            this.addEntry(new CreateFlatWorldScreen.DetailsList.LayerEntry((FlatLayerInfo)$$0.get($$1), $$1));
         }
      }

      public void setSelected(@Nullable CreateFlatWorldScreen.DetailsList.Entry $$0) {
         super.setSelected($$0);
         CreateFlatWorldScreen.this.updateButtonValidity();
      }

      public void resetRows() {
         int $$0 = this.children().indexOf(this.getSelected());
         this.clearEntries();
         this.populateList();
         List<CreateFlatWorldScreen.DetailsList.Entry> $$1 = this.children();
         if ($$0 >= 0 && $$0 < $$1.size()) {
            this.setSelected((CreateFlatWorldScreen.DetailsList.Entry)$$1.get($$0));
         }
      }

      void deleteLayer(CreateFlatWorldScreen.DetailsList.LayerEntry $$0) {
         List<FlatLayerInfo> $$1 = CreateFlatWorldScreen.this.generator.getLayersInfo();
         int $$2 = this.children().indexOf($$0);
         this.removeEntry($$0);
         $$1.remove($$0.layerInfo);
         this.setSelected($$1.isEmpty() ? null : (CreateFlatWorldScreen.DetailsList.Entry)this.children().get(Math.min($$2, $$1.size())));
         CreateFlatWorldScreen.this.generator.updateLayers();
         this.resetRows();
         CreateFlatWorldScreen.this.updateButtonValidity();
      }

      abstract static class Entry extends ObjectSelectionList.Entry<CreateFlatWorldScreen.DetailsList.Entry> {
      }

      static class HeaderEntry extends CreateFlatWorldScreen.DetailsList.Entry {
         private final Font font;

         public HeaderEntry(Font $$0) {
            this.font = $$0;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            $$0.drawString(this.font, CreateFlatWorldScreen.DetailsList.LAYER_MATERIAL_TITLE, this.getContentX(), this.getContentY(), -1);
            $$0.drawString(
               this.font,
               CreateFlatWorldScreen.DetailsList.HEIGHT_TITLE,
               this.getContentRight() - this.font.width(CreateFlatWorldScreen.DetailsList.HEIGHT_TITLE),
               this.getContentY(),
               -1
            );
         }

         @Override
         public Component getNarration() {
            return CommonComponents.joinForNarration(CreateFlatWorldScreen.DetailsList.LAYER_MATERIAL_TITLE, CreateFlatWorldScreen.DetailsList.HEIGHT_TITLE);
         }
      }

      class LayerEntry extends CreateFlatWorldScreen.DetailsList.Entry {
         final FlatLayerInfo layerInfo;
         private final int index;

         public LayerEntry(final FlatLayerInfo param2, final int param3) {
            this.layerInfo = $$0;
            this.index = $$1;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            BlockState $$5 = this.layerInfo.getBlockState();
            ItemStack $$6 = this.getDisplayItem($$5);
            this.blitSlot($$0, this.getContentX(), this.getContentY(), $$6);
            int $$7 = this.getContentYMiddle() - 9 / 2;
            $$0.drawString(CreateFlatWorldScreen.this.font, $$6.getHoverName(), this.getContentX() + 18 + 5, $$7, -1);
            Component $$8;
            if (this.index == 0) {
               $$8 = Component.translatable("createWorld.customize.flat.layer.top", this.layerInfo.getHeight());
            } else if (this.index == CreateFlatWorldScreen.this.generator.getLayersInfo().size() - 1) {
               $$8 = Component.translatable("createWorld.customize.flat.layer.bottom", this.layerInfo.getHeight());
            } else {
               $$8 = Component.translatable("createWorld.customize.flat.layer", this.layerInfo.getHeight());
            }

            $$0.drawString(CreateFlatWorldScreen.this.font, $$8, this.getContentRight() - CreateFlatWorldScreen.this.font.width($$8), $$7, -1);
         }

         private ItemStack getDisplayItem(BlockState $$0) {
            Item $$1 = $$0.getBlock().asItem();
            if ($$1 == Items.AIR) {
               if ($$0.is(Blocks.WATER)) {
                  $$1 = Items.WATER_BUCKET;
               } else if ($$0.is(Blocks.LAVA)) {
                  $$1 = Items.LAVA_BUCKET;
               }
            }

            return new ItemStack($$1);
         }

         @Override
         public Component getNarration() {
            ItemStack $$0 = this.getDisplayItem(this.layerInfo.getBlockState());
            return (Component)(!$$0.isEmpty()
               ? CommonComponents.joinForNarration(
                  Component.translatable("narrator.select", $$0.getHoverName()),
                  CreateFlatWorldScreen.DetailsList.HEIGHT_TITLE,
                  Component.literal(String.valueOf(this.layerInfo.getHeight()))
               )
               : CommonComponents.EMPTY);
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            DetailsList.this.setSelected((CreateFlatWorldScreen.DetailsList.Entry)this);
            return super.mouseClicked($$0, $$1);
         }

         private void blitSlot(GuiGraphics $$0, int $$1, int $$2, ItemStack $$3) {
            this.blitSlotBg($$0, $$1 + 1, $$2 + 1);
            if (!$$3.isEmpty()) {
               $$0.renderFakeItem($$3, $$1 + 2, $$2 + 2);
            }
         }

         private void blitSlotBg(GuiGraphics $$0, int $$1, int $$2) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, CreateFlatWorldScreen.SLOT_SPRITE, $$1, $$2, 18, 18);
         }
      }
   }
}
