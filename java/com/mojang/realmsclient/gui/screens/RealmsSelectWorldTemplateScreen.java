package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.TextRenderingUtils;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonLinks;
import org.slf4j.Logger;

public class RealmsSelectWorldTemplateScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   private static final Component SELECT_BUTTON_NAME = Component.translatable("mco.template.button.select");
   private static final Component TRAILER_BUTTON_NAME = Component.translatable("mco.template.button.trailer");
   private static final Component PUBLISHER_BUTTON_NAME = Component.translatable("mco.template.button.publisher");
   private static final int BUTTON_WIDTH = 100;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final Consumer<WorldTemplate> callback;
   RealmsSelectWorldTemplateScreen.WorldTemplateList worldTemplateList;
   private final RealmsServer.WorldType worldType;
   private final List<Component> subtitle;
   private Button selectButton;
   private Button trailerButton;
   private Button publisherButton;
   @Nullable
   WorldTemplate selectedTemplate = null;
   @Nullable
   String currentLink;
   @Nullable
   List<TextRenderingUtils.Line> noTemplatesMessage;

   public RealmsSelectWorldTemplateScreen(Component $$0, Consumer<WorldTemplate> $$1, RealmsServer.WorldType $$2, @Nullable WorldTemplatePaginatedList $$3) {
      this($$0, $$1, $$2, $$3, List.of());
   }

   public RealmsSelectWorldTemplateScreen(
      Component $$0, Consumer<WorldTemplate> $$1, RealmsServer.WorldType $$2, @Nullable WorldTemplatePaginatedList $$3, List<Component> $$4
   ) {
      super($$0);
      this.callback = $$1;
      this.worldType = $$2;
      if ($$3 == null) {
         this.worldTemplateList = new RealmsSelectWorldTemplateScreen.WorldTemplateList();
         this.fetchTemplatesAsync(new WorldTemplatePaginatedList(10));
      } else {
         this.worldTemplateList = new RealmsSelectWorldTemplateScreen.WorldTemplateList(Lists.<WorldTemplate>newArrayList($$3.templates));
         this.fetchTemplatesAsync($$3);
      }

      this.subtitle = $$4;
   }

   @Override
   public void init() {
      this.layout.setHeaderHeight(33 + this.subtitle.size() * (9 + 4));
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.title, this.font));
      this.subtitle.forEach($$1x -> $$0.addChild(new StringWidget($$1x, this.font).setColor(-4539718)));
      this.worldTemplateList = this.layout.addToContents(new RealmsSelectWorldTemplateScreen.WorldTemplateList(this.worldTemplateList.getTemplates()));
      LinearLayout $$1 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$1.defaultCellSetting().alignHorizontallyCenter();
      this.trailerButton = $$1.addChild(Button.builder(TRAILER_BUTTON_NAME, $$0x -> this.onTrailer()).width(100).build());
      this.selectButton = $$1.addChild(Button.builder(SELECT_BUTTON_NAME, $$0x -> this.selectTemplate()).width(100).build());
      $$1.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onClose()).width(100).build());
      this.publisherButton = $$1.addChild(Button.builder(PUBLISHER_BUTTON_NAME, $$0x -> this.onPublish()).width(100).build());
      this.updateButtonStates();
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.worldTemplateList.updateSize(this.width, this.layout);
      this.layout.arrangeElements();
   }

   @Override
   public Component getNarrationMessage() {
      List<Component> $$0 = Lists.<Component>newArrayListWithCapacity(2);
      $$0.add(this.title);
      $$0.addAll(this.subtitle);
      return CommonComponents.joinLines($$0);
   }

   void updateButtonStates() {
      this.publisherButton.visible = this.selectedTemplate != null && !this.selectedTemplate.link.isEmpty();
      this.trailerButton.visible = this.selectedTemplate != null && !this.selectedTemplate.trailer.isEmpty();
      this.selectButton.active = this.selectedTemplate != null;
   }

   @Override
   public void onClose() {
      this.callback.accept(null);
   }

   private void selectTemplate() {
      if (this.selectedTemplate != null) {
         this.callback.accept(this.selectedTemplate);
      }
   }

   private void onTrailer() {
      if (this.selectedTemplate != null && !this.selectedTemplate.trailer.isBlank()) {
         ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.trailer);
      }
   }

   private void onPublish() {
      if (this.selectedTemplate != null && !this.selectedTemplate.link.isBlank()) {
         ConfirmLinkScreen.confirmLinkNow(this, this.selectedTemplate.link);
      }
   }

   private void fetchTemplatesAsync(final WorldTemplatePaginatedList $$0) {
      (new Thread("realms-template-fetcher") {
            public void run() {
               WorldTemplatePaginatedList $$0x = $$0;
   
               Either<WorldTemplatePaginatedList, Exception> $$2;
               for(RealmsClient $$1 = RealmsClient.getOrCreate();
                  $$0x != null;
                  $$0x = (WorldTemplatePaginatedList)RealmsSelectWorldTemplateScreen.this.minecraft
                     .submit(
                        () -> {
                           if ($$2.right().isPresent()) {
                              RealmsSelectWorldTemplateScreen.LOGGER.error("Couldn't fetch templates", (Throwable)$$2.right().get());
                              if (RealmsSelectWorldTemplateScreen.this.worldTemplateList.isEmpty()) {
                                 RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose(
                                    I18n.get("mco.template.select.failure")
                                 );
                              }
            
                              return null;
                           } else {
                              WorldTemplatePaginatedList $$1xx = (WorldTemplatePaginatedList)$$2.left().get();
            
                              for(WorldTemplate $$2xx : $$1xx.templates) {
                                 RealmsSelectWorldTemplateScreen.this.worldTemplateList.addEntry($$2xx);
                              }
            
                              if ($$1xx.templates.isEmpty()) {
                                 if (RealmsSelectWorldTemplateScreen.this.worldTemplateList.isEmpty()) {
                                    String $$3 = I18n.get("mco.template.select.none", "%link");
                                    TextRenderingUtils.LineSegment $$4 = TextRenderingUtils.LineSegment.link(
                                       I18n.get("mco.template.select.none.linkTitle"), CommonLinks.REALMS_CONTENT_CREATION.toString()
                                    );
                                    RealmsSelectWorldTemplateScreen.this.noTemplatesMessage = TextRenderingUtils.decompose($$3, $$4);
                                 }
            
                                 return null;
                              } else {
                                 return $$1xx;
                              }
                           }
                        }
                     )
                     .join()
               ) {
                  $$2 = RealmsSelectWorldTemplateScreen.this.fetchTemplates($$0x, $$1);
               }
            }
         })
         .start();
   }

   Either<WorldTemplatePaginatedList, Exception> fetchTemplates(WorldTemplatePaginatedList $$0, RealmsClient $$1) {
      try {
         return Either.left($$1.fetchWorldTemplates($$0.page + 1, $$0.size, this.worldType));
      } catch (RealmsServiceException var4) {
         return Either.right(var4);
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      this.currentLink = null;
      if (this.noTemplatesMessage != null) {
         this.renderMultilineMessage($$0, $$1, $$2, this.noTemplatesMessage);
      }
   }

   private void renderMultilineMessage(GuiGraphics $$0, int $$1, int $$2, List<TextRenderingUtils.Line> $$3) {
      for(int $$4 = 0; $$4 < $$3.size(); ++$$4) {
         TextRenderingUtils.Line $$5 = (TextRenderingUtils.Line)$$3.get($$4);
         int $$6 = row(4 + $$4);
         int $$7 = $$5.segments.stream().mapToInt($$0x -> this.font.width($$0x.renderedText())).sum();
         int $$8 = this.width / 2 - $$7 / 2;

         for(TextRenderingUtils.LineSegment $$9 : $$5.segments) {
            int $$10 = $$9.isLink() ? -13408581 : -1;
            String $$11 = $$9.renderedText();
            $$0.drawString(this.font, $$11, $$8, $$6, $$10);
            int $$12 = $$8 + this.font.width($$11);
            if ($$9.isLink() && $$1 > $$8 && $$1 < $$12 && $$2 > $$6 - 3 && $$2 < $$6 + 8) {
               $$0.setTooltipForNextFrame(Component.literal($$9.getLinkUrl()), $$1, $$2);
               this.currentLink = $$9.getLinkUrl();
            }

            $$8 = $$12;
         }
      }
   }

   class Entry extends ObjectSelectionList.Entry<RealmsSelectWorldTemplateScreen.Entry> {
      private static final WidgetSprites WEBSITE_LINK_SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("icon/link"), ResourceLocation.withDefaultNamespace("icon/link_highlighted")
      );
      private static final WidgetSprites TRAILER_LINK_SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("icon/video_link"), ResourceLocation.withDefaultNamespace("icon/video_link_highlighted")
      );
      private static final Component PUBLISHER_LINK_TOOLTIP = Component.translatable("mco.template.info.tooltip");
      private static final Component TRAILER_LINK_TOOLTIP = Component.translatable("mco.template.trailer.tooltip");
      public final WorldTemplate template;
      @Nullable
      private ImageButton websiteButton;
      @Nullable
      private ImageButton trailerButton;

      public Entry(final WorldTemplate param2) {
         this.template = $$0;
         if (!$$0.link.isBlank()) {
            this.websiteButton = new ImageButton(
               15, 15, WEBSITE_LINK_SPRITES, ConfirmLinkScreen.confirmLink(RealmsSelectWorldTemplateScreen.this, $$0.link), PUBLISHER_LINK_TOOLTIP
            );
            this.websiteButton.setTooltip(Tooltip.create(PUBLISHER_LINK_TOOLTIP));
         }

         if (!$$0.trailer.isBlank()) {
            this.trailerButton = new ImageButton(
               15, 15, TRAILER_LINK_SPRITES, ConfirmLinkScreen.confirmLink(RealmsSelectWorldTemplateScreen.this, $$0.trailer), TRAILER_LINK_TOOLTIP
            );
            this.trailerButton.setTooltip(Tooltip.create(TRAILER_LINK_TOOLTIP));
         }
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         RealmsSelectWorldTemplateScreen.this.selectedTemplate = this.template;
         RealmsSelectWorldTemplateScreen.this.updateButtonStates();
         if ($$1 && this.isFocused()) {
            RealmsSelectWorldTemplateScreen.this.callback.accept(this.template);
         }

         if (this.websiteButton != null) {
            this.websiteButton.mouseClicked($$0, $$1);
         }

         if (this.trailerButton != null) {
            this.trailerButton.mouseClicked($$0, $$1);
         }

         return super.mouseClicked($$0, $$1);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.blit(
            RenderPipelines.GUI_TEXTURED,
            RealmsTextureManager.worldTemplate(this.template.id, this.template.image),
            this.getContentX() + 1,
            this.getContentY() + 1 + 1,
            0.0F,
            0.0F,
            38,
            38,
            38,
            38
         );
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, RealmsSelectWorldTemplateScreen.SLOT_FRAME_SPRITE, this.getContentX(), this.getContentY() + 1, 40, 40);
         int $$5 = 5;
         int $$6 = RealmsSelectWorldTemplateScreen.this.font.width(this.template.version);
         if (this.websiteButton != null) {
            this.websiteButton.setPosition(this.getContentRight() - $$6 - this.websiteButton.getWidth() - 10, this.getContentY());
            this.websiteButton.render($$0, $$1, $$2, $$4);
         }

         if (this.trailerButton != null) {
            this.trailerButton.setPosition(this.getContentRight() - $$6 - this.trailerButton.getWidth() * 2 - 15, this.getContentY());
            this.trailerButton.render($$0, $$1, $$2, $$4);
         }

         int $$7 = this.getContentX() + 45 + 20;
         int $$8 = this.getContentY() + 5;
         $$0.drawString(RealmsSelectWorldTemplateScreen.this.font, this.template.name, $$7, $$8, -1);
         $$0.drawString(RealmsSelectWorldTemplateScreen.this.font, this.template.version, this.getContentRight() - $$6 - 5, $$8, -6250336);
         $$0.drawString(RealmsSelectWorldTemplateScreen.this.font, this.template.author, $$7, $$8 + 9 + 5, -6250336);
         if (!this.template.recommendedPlayers.isBlank()) {
            $$0.drawString(RealmsSelectWorldTemplateScreen.this.font, this.template.recommendedPlayers, $$7, this.getContentBottom() - 9 / 2 - 5, -8355712);
         }
      }

      @Override
      public Component getNarration() {
         Component $$0 = CommonComponents.joinLines(
            Component.literal(this.template.name),
            Component.translatable("mco.template.select.narrate.authors", this.template.author),
            Component.literal(this.template.recommendedPlayers),
            Component.translatable("mco.template.select.narrate.version", this.template.version)
         );
         return Component.translatable("narrator.select", $$0);
      }
   }

   class WorldTemplateList extends ObjectSelectionList<RealmsSelectWorldTemplateScreen.Entry> {
      public WorldTemplateList() {
         this(Collections.emptyList());
      }

      public WorldTemplateList(final Iterable<WorldTemplate> param2) {
         super(
            Minecraft.getInstance(),
            RealmsSelectWorldTemplateScreen.this.width,
            RealmsSelectWorldTemplateScreen.this.layout.getContentHeight(),
            RealmsSelectWorldTemplateScreen.this.layout.getHeaderHeight(),
            46
         );
         $$0.forEach(this::addEntry);
      }

      public void addEntry(WorldTemplate $$0) {
         this.addEntry(RealmsSelectWorldTemplateScreen.this.new Entry($$0));
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         if (RealmsSelectWorldTemplateScreen.this.currentLink != null) {
            ConfirmLinkScreen.confirmLinkNow(RealmsSelectWorldTemplateScreen.this, RealmsSelectWorldTemplateScreen.this.currentLink);
            return true;
         } else {
            return super.mouseClicked($$0, $$1);
         }
      }

      public void setSelected(@Nullable RealmsSelectWorldTemplateScreen.Entry $$0) {
         super.setSelected($$0);
         RealmsSelectWorldTemplateScreen.this.selectedTemplate = $$0 == null ? null : $$0.template;
         RealmsSelectWorldTemplateScreen.this.updateButtonStates();
      }

      @Override
      public int getRowWidth() {
         return 300;
      }

      public boolean isEmpty() {
         return this.getItemCount() == 0;
      }

      public List<WorldTemplate> getTemplates() {
         return (List<WorldTemplate>)this.children().stream().map($$0 -> $$0.template).collect(Collectors.toList());
      }
   }
}
