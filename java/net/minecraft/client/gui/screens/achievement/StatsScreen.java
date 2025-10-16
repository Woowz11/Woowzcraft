package net.minecraft.client.gui.screens.achievement;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.LoadingTab;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class StatsScreen extends Screen {
   private static final Component TITLE = Component.translatable("gui.stats");
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   static final ResourceLocation HEADER_SPRITE = ResourceLocation.withDefaultNamespace("statistics/header");
   static final ResourceLocation SORT_UP_SPRITE = ResourceLocation.withDefaultNamespace("statistics/sort_up");
   static final ResourceLocation SORT_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("statistics/sort_down");
   private static final Component PENDING_TEXT = Component.translatable("multiplayer.downloadingStats");
   static final Component NO_VALUE_DISPLAY = Component.translatable("stats.none");
   private static final Component GENERAL_BUTTON = Component.translatable("stat.generalButton");
   private static final Component ITEMS_BUTTON = Component.translatable("stat.itemsButton");
   private static final Component MOBS_BUTTON = Component.translatable("stat.mobsButton");
   protected final Screen lastScreen;
   private static final int LIST_WIDTH = 280;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final TabManager tabManager = new TabManager($$1x -> {
   }, $$1x -> this.removeWidget($$1x));
   @Nullable
   private TabNavigationBar tabNavigationBar;
   final StatsCounter stats;
   private boolean isLoading = true;

   public StatsScreen(Screen $$0, StatsCounter $$1) {
      super(TITLE);
      this.lastScreen = $$0;
      this.stats = $$1;
   }

   @Override
   protected void init() {
      Component $$0 = PENDING_TEXT;
      this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
         .addTabs(
            new LoadingTab(this.getFont(), GENERAL_BUTTON, $$0),
            new LoadingTab(this.getFont(), ITEMS_BUTTON, $$0),
            new LoadingTab(this.getFont(), MOBS_BUTTON, $$0)
         )
         .build();
      this.addRenderableWidget(this.tabNavigationBar);
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.onClose()).width(200).build());
      this.tabNavigationBar.setTabActiveState(0, true);
      this.tabNavigationBar.setTabActiveState(1, false);
      this.tabNavigationBar.setTabActiveState(2, false);
      this.layout.visitWidgets($$0x -> {
         $$0x.setTabOrderGroup(1);
         this.addRenderableWidget($$0x);
      });
      this.tabNavigationBar.selectTab(0, false);
      this.repositionElements();
      this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
   }

   public void onStatsUpdated() {
      if (this.isLoading) {
         if (this.tabNavigationBar != null) {
            this.removeWidget(this.tabNavigationBar);
         }

         this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
            .addTabs(
               new StatsScreen.StatisticsTab(GENERAL_BUTTON, new StatsScreen.GeneralStatisticsList(this.minecraft)),
               new StatsScreen.StatisticsTab(ITEMS_BUTTON, new StatsScreen.ItemStatisticsList(this.minecraft)),
               new StatsScreen.StatisticsTab(MOBS_BUTTON, new StatsScreen.MobsStatisticsList(this.minecraft))
            )
            .build();
         this.setFocused(this.tabNavigationBar);
         this.addRenderableWidget(this.tabNavigationBar);
         this.setTabActiveStateAndTooltip(1);
         this.setTabActiveStateAndTooltip(2);
         this.tabNavigationBar.selectTab(0, false);
         this.repositionElements();
         this.isLoading = false;
      }
   }

   private void setTabActiveStateAndTooltip(int $$0) {
      if (this.tabNavigationBar != null) {
         boolean var10000;
         label20: {
            Object var4 = this.tabNavigationBar.getTabs().get($$0);
            if (var4 instanceof StatsScreen.StatisticsTab $$1 && !$$1.list.children().isEmpty()) {
               var10000 = true;
               break label20;
            }

            var10000 = false;
         }

         boolean $$2 = var10000;
         this.tabNavigationBar.setTabActiveState($$0, $$2);
         if ($$2) {
            this.tabNavigationBar.setTabTooltip($$0, null);
         } else {
            this.tabNavigationBar.setTabTooltip($$0, Tooltip.create(Component.translatable("gui.stats.none_found")));
         }
      }
   }

   @Override
   protected void repositionElements() {
      if (this.tabNavigationBar != null) {
         this.tabNavigationBar.setWidth(this.width);
         this.tabNavigationBar.arrangeElements();
         int $$0 = this.tabNavigationBar.getRectangle().bottom();
         ScreenRectangle $$1 = new ScreenRectangle(0, $$0, this.width, this.height - this.layout.getFooterHeight() - $$0);
         this.tabNavigationBar.getTabs().forEach($$1x -> $$1x.visitChildren($$1xx -> $$1xx.setHeight($$1.height())));
         this.tabManager.setTabArea($$1);
         this.layout.setHeaderHeight($$0);
         this.layout.arrangeElements();
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      return this.tabNavigationBar != null && this.tabNavigationBar.keyPressed($$0) ? true : super.keyPressed($$0);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   @Override
   protected void renderMenuBackground(GuiGraphics $$0) {
      $$0.blit(RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16);
      this.renderMenuBackground($$0, 0, this.layout.getHeaderHeight(), this.width, this.height);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   static String getTranslationKey(Stat<ResourceLocation> $$0) {
      return "stat." + $$0.getValue().toString().replace(':', '.');
   }

   class GeneralStatisticsList extends ObjectSelectionList<StatsScreen.GeneralStatisticsList.Entry> {
      public GeneralStatisticsList(final Minecraft param2) {
         super($$0, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 14);
         ObjectArrayList<Stat<ResourceLocation>> $$1 = new ObjectArrayList<>(Stats.CUSTOM.iterator());
         $$1.sort(Comparator.comparing($$0x -> I18n.get(StatsScreen.getTranslationKey($$0x))));

         for(Stat<ResourceLocation> $$2 : $$1) {
            this.addEntry(new StatsScreen.GeneralStatisticsList.Entry($$2));
         }
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      @Override
      protected void renderListBackground(GuiGraphics $$0) {
      }

      @Override
      protected void renderListSeparators(GuiGraphics $$0) {
      }

      class Entry extends ObjectSelectionList.Entry<StatsScreen.GeneralStatisticsList.Entry> {
         private final Stat<ResourceLocation> stat;
         private final Component statDisplay;

         Entry(final Stat<ResourceLocation> param2) {
            this.stat = $$0;
            this.statDisplay = Component.translatable(StatsScreen.getTranslationKey($$0));
         }

         private String getValueText() {
            return this.stat.format(StatsScreen.this.stats.getValue(this.stat));
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            int $$5 = this.getContentYMiddle() - 9 / 2;
            int $$6 = GeneralStatisticsList.this.children().indexOf(this);
            int $$7 = $$6 % 2 == 0 ? -1 : -4539718;
            $$0.drawString(StatsScreen.this.font, this.statDisplay, this.getContentX() + 2, $$5, $$7);
            String $$8 = this.getValueText();
            $$0.drawString(StatsScreen.this.font, $$8, this.getContentRight() - StatsScreen.this.font.width($$8) - 4, $$5, $$7);
         }

         @Override
         public Component getNarration() {
            return Component.translatable(
               "narrator.select", Component.empty().append(this.statDisplay).append(CommonComponents.SPACE).append(this.getValueText())
            );
         }
      }
   }

   class ItemStatisticsList extends ContainerObjectSelectionList<StatsScreen.ItemStatisticsList.Entry> {
      private static final int SLOT_BG_SIZE = 18;
      private static final int SLOT_STAT_HEIGHT = 22;
      private static final int SLOT_BG_Y = 1;
      private static final int SORT_NONE = 0;
      private static final int SORT_DOWN = -1;
      private static final int SORT_UP = 1;
      protected final List<StatType<Block>> blockColumns;
      protected final List<StatType<Item>> itemColumns;
      protected final Comparator<StatsScreen.ItemStatisticsList.ItemRow> itemStatSorter = new StatsScreen.ItemStatisticsList.ItemRowComparator();
      @Nullable
      protected StatType<?> sortColumn;
      protected int sortOrder;

      public ItemStatisticsList(final Minecraft param2) {
         super($$0, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 22);
         this.blockColumns = Lists.<StatType<Block>>newArrayList();
         this.blockColumns.add(Stats.BLOCK_MINED);
         this.itemColumns = Lists.<StatType<Item>>newArrayList(
            Stats.ITEM_BROKEN, Stats.ITEM_CRAFTED, Stats.ITEM_USED, Stats.ITEM_PICKED_UP, Stats.ITEM_DROPPED
         );
         Set<Item> $$1 = Sets.newIdentityHashSet();

         for(Item $$2 : BuiltInRegistries.ITEM) {
            boolean $$3 = false;

            for(StatType<Item> $$4 : this.itemColumns) {
               if ($$4.contains($$2) && StatsScreen.this.stats.getValue($$4.get($$2)) > 0) {
                  $$3 = true;
               }
            }

            if ($$3) {
               $$1.add($$2);
            }
         }

         for(Block $$5 : BuiltInRegistries.BLOCK) {
            boolean $$6 = false;

            for(StatType<Block> $$7 : this.blockColumns) {
               if ($$7.contains($$5) && StatsScreen.this.stats.getValue($$7.get($$5)) > 0) {
                  $$6 = true;
               }
            }

            if ($$6) {
               $$1.add($$5.asItem());
            }
         }

         $$1.remove(Items.AIR);
         if (!$$1.isEmpty()) {
            this.addEntry(new StatsScreen.ItemStatisticsList.HeaderEntry());

            for(Item $$8 : $$1) {
               this.addEntry(new StatsScreen.ItemStatisticsList.ItemRow($$8));
            }
         }
      }

      @Override
      protected void renderListBackground(GuiGraphics $$0) {
      }

      int getColumnX(int $$0) {
         return 75 + 40 * $$0;
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      StatType<?> getColumn(int $$0) {
         return $$0 < this.blockColumns.size() ? (StatType)this.blockColumns.get($$0) : (StatType)this.itemColumns.get($$0 - this.blockColumns.size());
      }

      int getColumnIndex(StatType<?> $$0) {
         int $$1 = this.blockColumns.indexOf($$0);
         if ($$1 >= 0) {
            return $$1;
         } else {
            int $$2 = this.itemColumns.indexOf($$0);
            return $$2 >= 0 ? $$2 + this.blockColumns.size() : -1;
         }
      }

      protected void sortByColumn(StatType<?> $$0) {
         if ($$0 != this.sortColumn) {
            this.sortColumn = $$0;
            this.sortOrder = -1;
         } else if (this.sortOrder == -1) {
            this.sortOrder = 1;
         } else {
            this.sortColumn = null;
            this.sortOrder = 0;
         }

         this.sortItems(this.itemStatSorter);
      }

      protected void sortItems(Comparator<StatsScreen.ItemStatisticsList.ItemRow> $$0) {
         List<StatsScreen.ItemStatisticsList.ItemRow> $$1 = this.getItemRows();
         $$1.sort($$0);
         this.clearEntriesExcept((StatsScreen.ItemStatisticsList.Entry)this.children().getFirst());

         for(StatsScreen.ItemStatisticsList.ItemRow $$2 : $$1) {
            this.addEntry($$2);
         }
      }

      private List<StatsScreen.ItemStatisticsList.ItemRow> getItemRows() {
         List<StatsScreen.ItemStatisticsList.ItemRow> $$0 = new ArrayList();
         this.children().forEach($$1 -> {
            if ($$1 instanceof StatsScreen.ItemStatisticsList.ItemRow $$2) {
               $$0.add($$2);
            }
         });
         return $$0;
      }

      @Override
      protected void renderListSeparators(GuiGraphics $$0) {
      }

      abstract static class Entry extends ContainerObjectSelectionList.Entry<StatsScreen.ItemStatisticsList.Entry> {
      }

      class HeaderEntry extends StatsScreen.ItemStatisticsList.Entry {
         private static final ResourceLocation BLOCK_MINED_SPRITE = ResourceLocation.withDefaultNamespace("statistics/block_mined");
         private static final ResourceLocation ITEM_BROKEN_SPRITE = ResourceLocation.withDefaultNamespace("statistics/item_broken");
         private static final ResourceLocation ITEM_CRAFTED_SPRITE = ResourceLocation.withDefaultNamespace("statistics/item_crafted");
         private static final ResourceLocation ITEM_USED_SPRITE = ResourceLocation.withDefaultNamespace("statistics/item_used");
         private static final ResourceLocation ITEM_PICKED_UP_SPRITE = ResourceLocation.withDefaultNamespace("statistics/item_picked_up");
         private static final ResourceLocation ITEM_DROPPED_SPRITE = ResourceLocation.withDefaultNamespace("statistics/item_dropped");
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton blockMined;
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton itemBroken;
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton itemCrafted;
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton itemUsed;
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton itemPickedUp;
         private final StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton itemDropped;
         private final List<AbstractWidget> children = new ArrayList();

         HeaderEntry() {
            this.blockMined = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 0, BLOCK_MINED_SPRITE);
            this.itemBroken = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 1, ITEM_BROKEN_SPRITE);
            this.itemCrafted = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 2, ITEM_CRAFTED_SPRITE);
            this.itemUsed = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 3, ITEM_USED_SPRITE);
            this.itemPickedUp = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 4, ITEM_PICKED_UP_SPRITE);
            this.itemDropped = new StatsScreen.ItemStatisticsList.HeaderEntry.StatSortButton(this, 5, ITEM_DROPPED_SPRITE);
            this.children.addAll(List.of(this.blockMined, this.itemBroken, this.itemCrafted, this.itemUsed, this.itemPickedUp, this.itemDropped));
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            this.blockMined.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(0) - 18, this.getContentY() + 1);
            this.blockMined.render($$0, $$1, $$2, $$4);
            this.itemBroken.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(1) - 18, this.getContentY() + 1);
            this.itemBroken.render($$0, $$1, $$2, $$4);
            this.itemCrafted.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(2) - 18, this.getContentY() + 1);
            this.itemCrafted.render($$0, $$1, $$2, $$4);
            this.itemUsed.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(3) - 18, this.getContentY() + 1);
            this.itemUsed.render($$0, $$1, $$2, $$4);
            this.itemPickedUp.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(4) - 18, this.getContentY() + 1);
            this.itemPickedUp.render($$0, $$1, $$2, $$4);
            this.itemDropped.setPosition(this.getContentX() + ItemStatisticsList.this.getColumnX(5) - 18, this.getContentY() + 1);
            this.itemDropped.render($$0, $$1, $$2, $$4);
            if (ItemStatisticsList.this.sortColumn != null) {
               int $$5 = ItemStatisticsList.this.getColumnX(ItemStatisticsList.this.getColumnIndex(ItemStatisticsList.this.sortColumn)) - 36;
               ResourceLocation $$6 = ItemStatisticsList.this.sortOrder == 1 ? StatsScreen.SORT_UP_SPRITE : StatsScreen.SORT_DOWN_SPRITE;
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$6, this.getContentX() + $$5, this.getContentY() + 1, 18, 18);
            }
         }

         @Override
         public List<? extends GuiEventListener> children() {
            return this.children;
         }

         @Override
         public List<? extends NarratableEntry> narratables() {
            return this.children;
         }

         class StatSortButton extends ImageButton {
            private final ResourceLocation sprite;

            StatSortButton(final StatsScreen.ItemStatisticsList.HeaderEntry param1, final int param2, final ResourceLocation param3) {
               super(
                  18,
                  18,
                  new WidgetSprites(StatsScreen.HEADER_SPRITE, StatsScreen.SLOT_SPRITE),
                  $$2 -> ItemStatisticsList.this.sortByColumn(ItemStatisticsList.this.getColumn($$0)),
                  ItemStatisticsList.this.getColumn($$0).getDisplayName()
               );
               this.sprite = $$1;
               this.setTooltip(Tooltip.create(this.getMessage()));
            }

            @Override
            public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
               ResourceLocation $$4 = this.sprites.get(this.isActive(), this.isHoveredOrFocused());
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$4, this.getX(), this.getY(), this.width, this.height);
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, this.sprite, this.getX(), this.getY(), this.width, this.height);
            }
         }
      }

      class ItemRow extends StatsScreen.ItemStatisticsList.Entry {
         private final Item item;
         private final StatsScreen.ItemStatisticsList.ItemRow.ItemRowWidget itemRowWidget;

         ItemRow(final Item param2) {
            this.item = $$0;
            this.itemRowWidget = new StatsScreen.ItemStatisticsList.ItemRow.ItemRowWidget($$0.getDefaultInstance());
         }

         protected Item getItem() {
            return this.item;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            this.itemRowWidget.setPosition(this.getContentX(), this.getContentY());
            this.itemRowWidget.render($$0, $$1, $$2, $$4);
            StatsScreen.ItemStatisticsList $$5 = ItemStatisticsList.this;
            int $$6 = $$5.children().indexOf(this);

            for(int $$7 = 0; $$7 < $$5.blockColumns.size(); ++$$7) {
               Item var11 = this.item;
               Stat<Block> $$9;
               if (var11 instanceof BlockItem $$8) {
                  $$9 = ((StatType)$$5.blockColumns.get($$7)).get($$8.getBlock());
               } else {
                  $$9 = null;
               }

               this.renderStat($$0, $$9, this.getContentX() + ItemStatisticsList.this.getColumnX($$7), this.getContentYMiddle() - 9 / 2, $$6 % 2 == 0);
            }

            for(int $$11 = 0; $$11 < $$5.itemColumns.size(); ++$$11) {
               this.renderStat(
                  $$0,
                  ((StatType)$$5.itemColumns.get($$11)).get(this.item),
                  this.getContentX() + ItemStatisticsList.this.getColumnX($$11 + $$5.blockColumns.size()),
                  this.getContentYMiddle() - 9 / 2,
                  $$6 % 2 == 0
               );
            }
         }

         protected void renderStat(GuiGraphics $$0, @Nullable Stat<?> $$1, int $$2, int $$3, boolean $$4) {
            Component $$5 = (Component)($$1 == null ? StatsScreen.NO_VALUE_DISPLAY : Component.literal($$1.format(StatsScreen.this.stats.getValue($$1))));
            $$0.drawString(StatsScreen.this.font, $$5, $$2 - StatsScreen.this.font.width($$5), $$3, $$4 ? -1 : -4539718);
         }

         @Override
         public List<? extends NarratableEntry> narratables() {
            return List.of(this.itemRowWidget);
         }

         @Override
         public List<? extends GuiEventListener> children() {
            return List.of(this.itemRowWidget);
         }

         class ItemRowWidget extends ItemDisplayWidget {
            ItemRowWidget(final ItemStack param2) {
               super(ItemStatisticsList.this.minecraft, 1, 1, 18, 18, $$0.getHoverName(), $$0, false, true);
            }

            @Override
            protected void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, StatsScreen.SLOT_SPRITE, ItemRow.this.getContentX(), ItemRow.this.getContentY(), 18, 18);
               super.renderWidget($$0, $$1, $$2, $$3);
            }

            @Override
            protected void renderTooltip(GuiGraphics $$0, int $$1, int $$2) {
               super.renderTooltip($$0, ItemRow.this.getContentX() + 18, ItemRow.this.getContentY() + 18);
            }
         }
      }

      class ItemRowComparator implements Comparator<StatsScreen.ItemStatisticsList.ItemRow> {
         public int compare(StatsScreen.ItemStatisticsList.ItemRow $$0, StatsScreen.ItemStatisticsList.ItemRow $$1) {
            Item $$2 = $$0.getItem();
            Item $$3 = $$1.getItem();
            int $$4;
            int $$5;
            if (ItemStatisticsList.this.sortColumn == null) {
               $$4 = 0;
               $$5 = 0;
            } else if (ItemStatisticsList.this.blockColumns.contains(ItemStatisticsList.this.sortColumn)) {
               StatType<Block> $$6 = ItemStatisticsList.this.sortColumn;
               $$4 = $$2 instanceof BlockItem ? StatsScreen.this.stats.getValue($$6, ((BlockItem)$$2).getBlock()) : -1;
               $$5 = $$3 instanceof BlockItem ? StatsScreen.this.stats.getValue($$6, ((BlockItem)$$3).getBlock()) : -1;
            } else {
               StatType<Item> $$9 = ItemStatisticsList.this.sortColumn;
               $$4 = StatsScreen.this.stats.getValue($$9, $$2);
               $$5 = StatsScreen.this.stats.getValue($$9, $$3);
            }

            return $$4 == $$5
               ? ItemStatisticsList.this.sortOrder * Integer.compare(Item.getId($$2), Item.getId($$3))
               : ItemStatisticsList.this.sortOrder * Integer.compare($$4, $$5);
         }
      }
   }

   class MobsStatisticsList extends ObjectSelectionList<StatsScreen.MobsStatisticsList.MobRow> {
      public MobsStatisticsList(final Minecraft param2) {
         super($$0, StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), 33, 9 * 4);

         for(EntityType<?> $$1 : BuiltInRegistries.ENTITY_TYPE) {
            if (StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get($$1)) > 0 || StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get($$1)) > 0) {
               this.addEntry(new StatsScreen.MobsStatisticsList.MobRow($$1));
            }
         }
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      @Override
      protected void renderListBackground(GuiGraphics $$0) {
      }

      @Override
      protected void renderListSeparators(GuiGraphics $$0) {
      }

      class MobRow extends ObjectSelectionList.Entry<StatsScreen.MobsStatisticsList.MobRow> {
         private final Component mobName;
         private final Component kills;
         private final Component killedBy;
         private final boolean hasKills;
         private final boolean wasKilledBy;

         public MobRow(final EntityType<?> param2) {
            this.mobName = $$0.getDescription();
            int $$1 = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED.get($$0));
            if ($$1 == 0) {
               this.kills = Component.translatable("stat_type.minecraft.killed.none", this.mobName);
               this.hasKills = false;
            } else {
               this.kills = Component.translatable("stat_type.minecraft.killed", $$1, this.mobName);
               this.hasKills = true;
            }

            int $$2 = StatsScreen.this.stats.getValue(Stats.ENTITY_KILLED_BY.get($$0));
            if ($$2 == 0) {
               this.killedBy = Component.translatable("stat_type.minecraft.killed_by.none", this.mobName);
               this.wasKilledBy = false;
            } else {
               this.killedBy = Component.translatable("stat_type.minecraft.killed_by", this.mobName, $$2);
               this.wasKilledBy = true;
            }
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            $$0.drawString(StatsScreen.this.font, this.mobName, this.getContentX() + 2, this.getContentY() + 1, -1);
            $$0.drawString(StatsScreen.this.font, this.kills, this.getContentX() + 2 + 10, this.getContentY() + 1 + 9, this.hasKills ? -4539718 : -8355712);
            $$0.drawString(
               StatsScreen.this.font, this.killedBy, this.getContentX() + 2 + 10, this.getContentY() + 1 + 9 * 2, this.wasKilledBy ? -4539718 : -8355712
            );
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.kills, this.killedBy));
         }
      }
   }

   class StatisticsTab extends GridLayoutTab {
      protected final AbstractSelectionList<?> list;

      public StatisticsTab(final Component param2, final AbstractSelectionList<?> param3) {
         super($$0);
         this.layout.addChild($$1, 1, 1);
         this.list = $$1;
      }

      @Override
      public void doLayout(ScreenRectangle $$0) {
         this.list.updateSizeAndPosition(StatsScreen.this.width, StatsScreen.this.layout.getContentHeight(), StatsScreen.this.layout.getHeaderHeight());
         super.doLayout($$0);
      }
   }
}
