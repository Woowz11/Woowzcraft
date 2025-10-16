package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2BooleanLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

public class ExperimentsScreen extends Screen {
   private static final Component TITLE = Component.translatable("selectWorld.experiments");
   private static final Component INFO = Component.translatable("selectWorld.experiments.info").withStyle(ChatFormatting.RED);
   private static final int MAIN_CONTENT_WIDTH = 310;
   private static final int SCROLL_AREA_MIN_HEIGHT = 130;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Screen parent;
   private final PackRepository packRepository;
   private final Consumer<PackRepository> output;
   private final Object2BooleanMap<Pack> packs = new Object2BooleanLinkedOpenHashMap<>();
   @Nullable
   private ScrollableLayout scrollArea;

   public ExperimentsScreen(Screen $$0, PackRepository $$1, Consumer<PackRepository> $$2) {
      super(TITLE);
      this.parent = $$0;
      this.packRepository = $$1;
      this.output = $$2;

      for(Pack $$3 : $$1.getAvailablePacks()) {
         if ($$3.getPackSource() == PackSource.FEATURE) {
            this.packs.put($$3, $$1.getSelectedPacks().contains($$3));
         }
      }
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      LinearLayout $$0 = this.layout.addToContents(LinearLayout.vertical());
      $$0.addChild(new MultiLineTextWidget(INFO, this.font).setMaxWidth(310), $$0x -> $$0x.paddingBottom(15));
      SwitchGrid.Builder $$1 = SwitchGrid.builder(299).withInfoUnderneath(2, true).withRowSpacing(4);
      this.packs
         .forEach(
            ($$1x, $$2x) -> $$1.addSwitch(getHumanReadableTitle($$1x), () -> this.packs.getBoolean($$1x), $$1xx -> this.packs.put($$1x, $$1xx.booleanValue()))
                  .withInfo($$1x.getDescription())
         );
      Layout $$2 = $$1.build().layout();
      this.scrollArea = new ScrollableLayout(this.minecraft, $$2, 130);
      this.scrollArea.setMinWidth(310);
      $$0.addChild(this.scrollArea);
      LinearLayout $$3 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$3.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.onDone()).build());
      $$3.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onClose()).build());
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
   }

   private static Component getHumanReadableTitle(Pack $$0) {
      String $$1 = "dataPack." + $$0.getId() + ".name";
      return (Component)(I18n.exists($$1) ? Component.translatable($$1) : $$0.getTitle());
   }

   @Override
   protected void repositionElements() {
      this.scrollArea.setMaxHeight(130);
      this.layout.arrangeElements();
      int $$0 = this.height - this.layout.getFooterHeight() - this.scrollArea.getRectangle().bottom();
      this.scrollArea.setMaxHeight(this.scrollArea.getHeight() + $$0);
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), INFO);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private void onDone() {
      List<Pack> $$0 = new ArrayList(this.packRepository.getSelectedPacks());
      List<Pack> $$1 = new ArrayList();
      this.packs.forEach(($$2, $$3) -> {
         $$0.remove($$2);
         if ($$3) {
            $$1.add($$2);
         }
      });
      $$0.addAll(Lists.reverse($$1));
      this.packRepository.setSelected($$0.stream().map(Pack::getId).toList());
      this.output.accept(this.packRepository);
   }
}
