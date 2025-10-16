package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ErrorScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LoadingDotsText;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import org.slf4j.Logger;

public class WorldSelectionList extends ObjectSelectionList<WorldSelectionList.Entry> {
   public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault());
   static final ResourceLocation ERROR_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/error_highlighted");
   static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("world_list/error");
   static final ResourceLocation MARKED_JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/marked_join_highlighted");
   static final ResourceLocation MARKED_JOIN_SPRITE = ResourceLocation.withDefaultNamespace("world_list/marked_join");
   static final ResourceLocation WARNING_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/warning_highlighted");
   static final ResourceLocation WARNING_SPRITE = ResourceLocation.withDefaultNamespace("world_list/warning");
   static final ResourceLocation JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("world_list/join_highlighted");
   static final ResourceLocation JOIN_SPRITE = ResourceLocation.withDefaultNamespace("world_list/join");
   static final Logger LOGGER = LogUtils.getLogger();
   static final Component FROM_NEWER_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.fromNewerVersion1").withStyle(ChatFormatting.RED);
   static final Component FROM_NEWER_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.fromNewerVersion2").withStyle(ChatFormatting.RED);
   static final Component SNAPSHOT_TOOLTIP_1 = Component.translatable("selectWorld.tooltip.snapshot1").withStyle(ChatFormatting.GOLD);
   static final Component SNAPSHOT_TOOLTIP_2 = Component.translatable("selectWorld.tooltip.snapshot2").withStyle(ChatFormatting.GOLD);
   static final Component WORLD_LOCKED_TOOLTIP = Component.translatable("selectWorld.locked").withStyle(ChatFormatting.RED);
   static final Component WORLD_REQUIRES_CONVERSION = Component.translatable("selectWorld.conversion.tooltip").withStyle(ChatFormatting.RED);
   static final Component INCOMPATIBLE_VERSION_TOOLTIP = Component.translatable("selectWorld.incompatible.tooltip").withStyle(ChatFormatting.RED);
   static final Component WORLD_EXPERIMENTAL = Component.translatable("selectWorld.experimental");
   private final Screen screen;
   private CompletableFuture<List<LevelSummary>> pendingLevels;
   @Nullable
   private List<LevelSummary> currentlyDisplayedLevels;
   private final WorldSelectionList.LoadingHeader loadingHeader;
   final WorldSelectionList.EntryType entryType;
   private String filter;
   private boolean hasPolled;
   @Nullable
   private final Consumer<LevelSummary> onEntrySelect;
   @Nullable
   final Consumer<WorldSelectionList.WorldListEntry> onEntryInteract;

   WorldSelectionList(
      Screen $$0,
      Minecraft $$1,
      int $$2,
      int $$3,
      String $$4,
      @Nullable WorldSelectionList $$5,
      @Nullable Consumer<LevelSummary> $$6,
      @Nullable Consumer<WorldSelectionList.WorldListEntry> $$7,
      WorldSelectionList.EntryType $$8
   ) {
      super($$1, $$2, $$3, 0, 36);
      this.screen = $$0;
      this.loadingHeader = new WorldSelectionList.LoadingHeader($$1);
      this.filter = $$4;
      this.onEntrySelect = $$6;
      this.onEntryInteract = $$7;
      this.entryType = $$8;
      if ($$5 != null) {
         this.pendingLevels = $$5.pendingLevels;
      } else {
         this.pendingLevels = this.loadLevels();
      }

      this.addEntry(this.loadingHeader);
      this.handleNewLevels(this.pollLevelsIgnoreErrors());
   }

   @Override
   protected void clearEntries() {
      this.children().forEach(WorldSelectionList.Entry::close);
      super.clearEntries();
   }

   @Nullable
   private List<LevelSummary> pollLevelsIgnoreErrors() {
      try {
         List<LevelSummary> $$0 = (List)this.pendingLevels.getNow(null);
         if (this.entryType == WorldSelectionList.EntryType.UPLOAD_WORLD) {
            if ($$0 == null || this.hasPolled) {
               return null;
            }

            this.hasPolled = true;
            $$0 = $$0.stream().filter(LevelSummary::canUpload).toList();
         }

         return $$0;
      } catch (CancellationException | CompletionException var2) {
         return null;
      }
   }

   public void reloadWorldList() {
      this.pendingLevels = this.loadLevels();
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      List<LevelSummary> $$4 = this.pollLevelsIgnoreErrors();
      if ($$4 != this.currentlyDisplayedLevels) {
         this.handleNewLevels($$4);
      }

      super.renderWidget($$0, $$1, $$2, $$3);
   }

   private void handleNewLevels(@Nullable List<LevelSummary> $$0) {
      if ($$0 != null) {
         if ($$0.isEmpty()) {
            switch(this.entryType.ordinal()) {
               case 0:
                  CreateWorldScreen.openFresh(this.minecraft, () -> this.minecraft.setScreen(null));
                  break;
               case 1:
                  this.clearEntries();
                  this.addEntry(new WorldSelectionList.NoWorldsEntry(Component.translatable("mco.upload.select.world.none"), this.screen.getFont()));
            }
         } else {
            this.fillLevels(this.filter, $$0);
            this.currentlyDisplayedLevels = $$0;
         }
      }
   }

   public void updateFilter(String $$0) {
      if (this.currentlyDisplayedLevels != null && !$$0.equals(this.filter)) {
         this.fillLevels($$0, this.currentlyDisplayedLevels);
      }

      this.filter = $$0;
   }

   private CompletableFuture<List<LevelSummary>> loadLevels() {
      LevelStorageSource.LevelCandidates $$0;
      try {
         $$0 = this.minecraft.getLevelSource().findLevelCandidates();
      } catch (LevelStorageException var3) {
         LOGGER.error("Couldn't load level list", var3);
         this.handleLevelLoadFailure(var3.getMessageComponent());
         return CompletableFuture.completedFuture(List.of());
      }

      return this.minecraft.getLevelSource().loadLevelSummaries($$0).exceptionally($$0 -> {
         this.minecraft.delayCrash(CrashReport.forThrowable($$0, "Couldn't load level list"));
         return List.of();
      });
   }

   private void fillLevels(String $$0, List<LevelSummary> $$1) {
      List<WorldSelectionList.Entry> $$2 = new ArrayList();
      Optional<WorldSelectionList.WorldListEntry> $$3 = this.getSelectedOpt();
      WorldSelectionList.WorldListEntry $$4 = null;

      for(LevelSummary $$5 : $$1.stream().filter($$1x -> this.filterAccepts($$0.toLowerCase(Locale.ROOT), $$1x)).toList()) {
         WorldSelectionList.WorldListEntry $$6 = new WorldSelectionList.WorldListEntry(this, $$5);
         if ($$3.isPresent() && ((WorldSelectionList.WorldListEntry)$$3.get()).getLevelSummary().getLevelId().equals($$6.getLevelSummary().getLevelId())) {
            $$4 = $$6;
         }

         $$2.add($$6);
      }

      this.removeEntries(this.children().stream().filter($$1x -> !$$2.contains($$1x)).toList());
      $$2.forEach($$0x -> {
         if (!this.children().contains($$0x)) {
            this.addEntry($$0x);
         }
      });
      this.setSelected((WorldSelectionList.Entry)$$4);
      this.notifyListUpdated();
   }

   private boolean filterAccepts(String $$0, LevelSummary $$1) {
      return $$1.getLevelName().toLowerCase(Locale.ROOT).contains($$0) || $$1.getLevelId().toLowerCase(Locale.ROOT).contains($$0);
   }

   private void notifyListUpdated() {
      this.refreshScrollAmount();
      this.screen.triggerImmediateNarration(true);
   }

   private void handleLevelLoadFailure(Component $$0) {
      this.minecraft.setScreen(new ErrorScreen(Component.translatable("selectWorld.unable_to_load"), $$0));
   }

   @Override
   public int getRowWidth() {
      return 270;
   }

   public void setSelected(@Nullable WorldSelectionList.Entry $$0) {
      super.setSelected($$0);
      if (this.onEntrySelect != null) {
         this.onEntrySelect.accept($$0 instanceof WorldSelectionList.WorldListEntry $$1 ? $$1.summary : null);
      }
   }

   public Optional<WorldSelectionList.WorldListEntry> getSelectedOpt() {
      WorldSelectionList.Entry $$0 = this.getSelected();
      return $$0 instanceof WorldSelectionList.WorldListEntry $$1 ? Optional.of($$1) : Optional.empty();
   }

   public void returnToScreen() {
      this.reloadWorldList();
      this.minecraft.setScreen(this.screen);
   }

   public Screen getScreen() {
      return this.screen;
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      if (this.children().contains(this.loadingHeader)) {
         this.loadingHeader.updateNarration($$0);
      } else {
         super.updateWidgetNarration($$0);
      }
   }

   public static class Builder {
      private final Minecraft minecraft;
      private final Screen screen;
      private int width;
      private int height;
      private String filter = "";
      private WorldSelectionList.EntryType type = WorldSelectionList.EntryType.SINGLEPLAYER;
      @Nullable
      private WorldSelectionList oldList = null;
      @Nullable
      private Consumer<LevelSummary> onEntrySelect = null;
      @Nullable
      private Consumer<WorldSelectionList.WorldListEntry> onEntryInteract = null;

      public Builder(Minecraft $$0, Screen $$1) {
         this.minecraft = $$0;
         this.screen = $$1;
      }

      public WorldSelectionList.Builder width(int $$0) {
         this.width = $$0;
         return this;
      }

      public WorldSelectionList.Builder height(int $$0) {
         this.height = $$0;
         return this;
      }

      public WorldSelectionList.Builder filter(String $$0) {
         this.filter = $$0;
         return this;
      }

      public WorldSelectionList.Builder oldList(@Nullable WorldSelectionList $$0) {
         this.oldList = $$0;
         return this;
      }

      public WorldSelectionList.Builder onEntrySelect(Consumer<LevelSummary> $$0) {
         this.onEntrySelect = $$0;
         return this;
      }

      public WorldSelectionList.Builder onEntryInteract(Consumer<WorldSelectionList.WorldListEntry> $$0) {
         this.onEntryInteract = $$0;
         return this;
      }

      public WorldSelectionList.Builder uploadWorld() {
         this.type = WorldSelectionList.EntryType.UPLOAD_WORLD;
         return this;
      }

      public WorldSelectionList build() {
         return new WorldSelectionList(
            this.screen, this.minecraft, this.width, this.height, this.filter, this.oldList, this.onEntrySelect, this.onEntryInteract, this.type
         );
      }
   }

   public abstract static class Entry extends ObjectSelectionList.Entry<WorldSelectionList.Entry> implements AutoCloseable {
      public void close() {
      }

      @Nullable
      public LevelSummary getLevelSummary() {
         return null;
      }
   }

   public static enum EntryType {
      SINGLEPLAYER,
      UPLOAD_WORLD;
   }

   public static class LoadingHeader extends WorldSelectionList.Entry {
      private static final Component LOADING_LABEL = Component.translatable("selectWorld.loading_list");
      private final Minecraft minecraft;

      public LoadingHeader(Minecraft $$0) {
         this.minecraft = $$0;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = (this.minecraft.screen.width - this.minecraft.font.width(LOADING_LABEL)) / 2;
         int $$6 = this.getContentY() + (this.getContentHeight() - 9) / 2;
         $$0.drawString(this.minecraft.font, LOADING_LABEL, $$5, $$6, -1);
         String $$7 = LoadingDotsText.get(Util.getMillis());
         int $$8 = (this.minecraft.screen.width - this.minecraft.font.width($$7)) / 2;
         int $$9 = $$6 + 9;
         $$0.drawString(this.minecraft.font, $$7, $$8, $$9, -8355712);
      }

      @Override
      public Component getNarration() {
         return LOADING_LABEL;
      }
   }

   public static final class NoWorldsEntry extends WorldSelectionList.Entry {
      private final StringWidget stringWidget;

      public NoWorldsEntry(Component $$0, Font $$1) {
         this.stringWidget = new StringWidget($$0, $$1);
      }

      @Override
      public Component getNarration() {
         return this.stringWidget.getMessage();
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.stringWidget
            .setPosition(this.getContentXMiddle() - this.stringWidget.getWidth() / 2, this.getContentYMiddle() - this.stringWidget.getHeight() / 2);
         this.stringWidget.render($$0, $$1, $$2, $$4);
      }
   }

   public static final class WorldListEntry extends WorldSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final int ICON_HEIGHT = 32;
      private final WorldSelectionList list;
      private final Minecraft minecraft;
      private final Screen screen;
      final LevelSummary summary;
      private final FaviconTexture icon;
      private final StringWidget worldNameText;
      private final StringWidget idAndLastPlayedText;
      private final StringWidget infoText;
      @Nullable
      private Path iconFile;

      public WorldListEntry(WorldSelectionList $$0, LevelSummary $$1) {
         this.list = $$0;
         this.minecraft = $$0.minecraft;
         this.screen = $$0.getScreen();
         this.summary = $$1;
         this.icon = FaviconTexture.forWorld(this.minecraft.getTextureManager(), $$1.getLevelId());
         this.iconFile = $$1.getIcon();
         int $$2 = $$0.getRowWidth() - this.getTextX() - 2;
         Component $$3 = Component.literal($$1.getLevelName());
         this.worldNameText = new StringWidget($$3, this.minecraft.font);
         this.worldNameText.setMaxWidth($$2);
         if (this.minecraft.font.width($$3) > $$2) {
            this.worldNameText.setTooltip(Tooltip.create($$3));
         }

         String $$4 = $$1.getLevelId();
         long $$5 = $$1.getLastPlayed();
         if ($$5 != -1L) {
            $$4 = $$4 + " (" + WorldSelectionList.DATE_FORMAT.format(Instant.ofEpochMilli($$5)) + ")";
         }

         Component $$6 = Component.literal($$4);
         this.idAndLastPlayedText = new StringWidget($$6, this.minecraft.font).setColor(-8355712);
         this.idAndLastPlayedText.setMaxWidth($$2);
         if (this.minecraft.font.width($$4) > $$2) {
            this.idAndLastPlayedText.setTooltip(Tooltip.create($$6));
         }

         Component $$7 = $$1.getInfo();
         this.infoText = new StringWidget($$7, this.minecraft.font).setColor(-8355712);
         this.infoText.setMaxWidth($$2);
         if (this.minecraft.font.width($$7) > $$2) {
            this.infoText.setTooltip(Tooltip.create($$7));
         }

         this.validateIconFile();
         this.loadIcon();
      }

      private void validateIconFile() {
         if (this.iconFile != null) {
            try {
               BasicFileAttributes $$0 = Files.readAttributes(this.iconFile, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
               if ($$0.isSymbolicLink()) {
                  List<ForbiddenSymlinkInfo> $$1 = this.minecraft.directoryValidator().validateSymlink(this.iconFile);
                  if (!$$1.isEmpty()) {
                     WorldSelectionList.LOGGER.warn("{}", ContentValidationException.getMessage(this.iconFile, $$1));
                     this.iconFile = null;
                  } else {
                     $$0 = Files.readAttributes(this.iconFile, BasicFileAttributes.class);
                  }
               }

               if (!$$0.isRegularFile()) {
                  this.iconFile = null;
               }
            } catch (NoSuchFileException var3) {
               this.iconFile = null;
            } catch (IOException var4) {
               WorldSelectionList.LOGGER.error("could not validate symlink", var4);
               this.iconFile = null;
            }
         }
      }

      @Override
      public Component getNarration() {
         Component $$0 = Component.translatable(
            "narrator.select.world_info",
            this.summary.getLevelName(),
            Component.translationArg(new Date(this.summary.getLastPlayed())),
            this.summary.getInfo()
         );
         if (this.summary.isLocked()) {
            $$0 = CommonComponents.joinForNarration($$0, WorldSelectionList.WORLD_LOCKED_TOOLTIP);
         }

         if (this.summary.isExperimental()) {
            $$0 = CommonComponents.joinForNarration($$0, WorldSelectionList.WORLD_EXPERIMENTAL);
         }

         return Component.translatable("narrator.select", $$0);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = this.getTextX();
         this.worldNameText.setPosition($$5, this.getContentY() + 1);
         this.worldNameText.render($$0, $$1, $$2, $$4);
         this.idAndLastPlayedText.setPosition($$5, this.getContentY() + 9 + 3);
         this.idAndLastPlayedText.render($$0, $$1, $$2, $$4);
         this.infoText.setPosition($$5, this.getContentY() + 9 + 9 + 3);
         this.infoText.render($$0, $$1, $$2, $$4);
         $$0.blit(RenderPipelines.GUI_TEXTURED, this.icon.textureLocation(), this.getContentX(), this.getContentY(), 0.0F, 0.0F, 32, 32, 32, 32);
         if (this.list.entryType == WorldSelectionList.EntryType.SINGLEPLAYER && (this.minecraft.options.touchscreen().get() || $$3)) {
            $$0.fill(this.getContentX(), this.getContentY(), this.getContentX() + 32, this.getContentY() + 32, -1601138544);
            int $$6 = $$1 - this.getContentX();
            boolean $$7 = $$6 < 32;
            ResourceLocation $$8 = $$7 ? WorldSelectionList.JOIN_HIGHLIGHTED_SPRITE : WorldSelectionList.JOIN_SPRITE;
            ResourceLocation $$9 = $$7 ? WorldSelectionList.WARNING_HIGHLIGHTED_SPRITE : WorldSelectionList.WARNING_SPRITE;
            ResourceLocation $$10 = $$7 ? WorldSelectionList.ERROR_HIGHLIGHTED_SPRITE : WorldSelectionList.ERROR_SPRITE;
            ResourceLocation $$11 = $$7 ? WorldSelectionList.MARKED_JOIN_HIGHLIGHTED_SPRITE : WorldSelectionList.MARKED_JOIN_SPRITE;
            if (this.summary instanceof LevelSummary.SymlinkLevelSummary || this.summary instanceof LevelSummary.CorruptedLevelSummary) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$10, this.getContentX(), this.getContentY(), 32, 32);
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$11, this.getContentX(), this.getContentY(), 32, 32);
               return;
            }

            if (this.summary.isLocked()) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$10, this.getContentX(), this.getContentY(), 32, 32);
               if ($$7) {
                  $$0.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.WORLD_LOCKED_TOOLTIP, 175), $$1, $$2);
               }
            } else if (this.summary.requiresManualConversion()) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$10, this.getContentX(), this.getContentY(), 32, 32);
               if ($$7) {
                  $$0.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.WORLD_REQUIRES_CONVERSION, 175), $$1, $$2);
               }
            } else if (!this.summary.isCompatible()) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$10, this.getContentX(), this.getContentY(), 32, 32);
               if ($$7) {
                  $$0.setTooltipForNextFrame(this.minecraft.font.split(WorldSelectionList.INCOMPATIBLE_VERSION_TOOLTIP, 175), $$1, $$2);
               }
            } else if (this.summary.shouldBackup()) {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$11, this.getContentX(), this.getContentY(), 32, 32);
               if (this.summary.isDowngrade()) {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$10, this.getContentX(), this.getContentY(), 32, 32);
                  if ($$7) {
                     $$0.setTooltipForNextFrame(
                        ImmutableList.of(
                           WorldSelectionList.FROM_NEWER_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.FROM_NEWER_TOOLTIP_2.getVisualOrderText()
                        ),
                        $$1,
                        $$2
                     );
                  }
               } else if (!SharedConstants.getCurrentVersion().stable()) {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$9, this.getContentX(), this.getContentY(), 32, 32);
                  if ($$7) {
                     $$0.setTooltipForNextFrame(
                        ImmutableList.of(
                           WorldSelectionList.SNAPSHOT_TOOLTIP_1.getVisualOrderText(), WorldSelectionList.SNAPSHOT_TOOLTIP_2.getVisualOrderText()
                        ),
                        $$1,
                        $$2
                     );
                  }
               }
            } else {
               $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$8, this.getContentX(), this.getContentY(), 32, 32);
            }
         }
      }

      private int getTextX() {
         return this.getContentX() + 32 + 3;
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         if (this.canInteract()
            && ($$1 || $$0.x() - (double)this.list.getRowLeft() <= 32.0 && this.list.entryType == WorldSelectionList.EntryType.SINGLEPLAYER)) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            Consumer<WorldSelectionList.WorldListEntry> $$2 = this.list.onEntryInteract;
            if ($$2 != null) {
               $$2.accept(this);
               return true;
            }
         }

         return super.mouseClicked($$0, $$1);
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isSelection() && this.canInteract()) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            Consumer<WorldSelectionList.WorldListEntry> $$1 = this.list.onEntryInteract;
            if ($$1 != null) {
               $$1.accept(this);
               return true;
            }
         }

         return super.keyPressed($$0);
      }

      public boolean canInteract() {
         return this.summary.primaryActionActive() || this.list.entryType == WorldSelectionList.EntryType.UPLOAD_WORLD;
      }

      public void joinWorld() {
         if (this.summary.primaryActionActive()) {
            if (this.summary instanceof LevelSummary.SymlinkLevelSummary) {
               this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
            } else {
               this.minecraft.createWorldOpenFlows().openWorld(this.summary.getLevelId(), this.list::returnToScreen);
            }
         }
      }

      public void deleteWorld() {
         this.minecraft
            .setScreen(
               new ConfirmScreen(
                  $$0 -> {
                     if ($$0) {
                        this.minecraft.setScreen(new ProgressScreen(true));
                        this.doDeleteWorld();
                     }
         
                     this.list.returnToScreen();
                  },
                  Component.translatable("selectWorld.deleteQuestion"),
                  Component.translatable("selectWorld.deleteWarning", this.summary.getLevelName()),
                  Component.translatable("selectWorld.deleteButton"),
                  CommonComponents.GUI_CANCEL
               )
            );
      }

      public void doDeleteWorld() {
         LevelStorageSource $$0 = this.minecraft.getLevelSource();
         String $$1 = this.summary.getLevelId();

         try (LevelStorageSource.LevelStorageAccess $$2 = $$0.createAccess($$1)) {
            $$2.deleteLevel();
         } catch (IOException var8) {
            SystemToast.onWorldDeleteFailure(this.minecraft, $$1);
            WorldSelectionList.LOGGER.error("Failed to delete world {}", $$1, var8);
         }
      }

      public void editWorld() {
         this.queueLoadScreen();
         String $$0 = this.summary.getLevelId();

         LevelStorageSource.LevelStorageAccess $$1;
         try {
            $$1 = this.minecraft.getLevelSource().validateAndCreateAccess($$0);
         } catch (IOException var6) {
            SystemToast.onWorldAccessFailure(this.minecraft, $$0);
            WorldSelectionList.LOGGER.error("Failed to access level {}", $$0, var6);
            this.list.reloadWorldList();
            return;
         } catch (ContentValidationException var7) {
            WorldSelectionList.LOGGER.warn("{}", var7.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
            return;
         }

         EditWorldScreen $$5;
         try {
            $$5 = EditWorldScreen.create(this.minecraft, $$1, $$1 -> {
               $$1.safeClose();
               this.list.returnToScreen();
            });
         } catch (NbtException | ReportedNbtException | IOException var5) {
            $$1.safeClose();
            SystemToast.onWorldAccessFailure(this.minecraft, $$0);
            WorldSelectionList.LOGGER.error("Failed to load world data {}", $$0, var5);
            this.list.reloadWorldList();
            return;
         }

         this.minecraft.setScreen($$5);
      }

      public void recreateWorld() {
         this.queueLoadScreen();

         try (LevelStorageSource.LevelStorageAccess $$0 = this.minecraft.getLevelSource().validateAndCreateAccess(this.summary.getLevelId())) {
            Pair<LevelSettings, WorldCreationContext> $$1 = this.minecraft.createWorldOpenFlows().recreateWorldData($$0);
            LevelSettings $$2 = $$1.getFirst();
            WorldCreationContext $$3 = (WorldCreationContext)$$1.getSecond();
            Path $$4 = CreateWorldScreen.createTempDataPackDirFromExistingWorld($$0.getLevelPath(LevelResource.DATAPACK_DIR), this.minecraft);
            $$3.validate();
            if ($$3.options().isOldCustomizedWorld()) {
               this.minecraft
                  .setScreen(
                     new ConfirmScreen(
                        $$3x -> this.minecraft
                              .setScreen(
                                 (Screen)($$3x ? CreateWorldScreen.createFromExisting(this.minecraft, this.list::returnToScreen, $$2, $$3, $$4) : this.screen)
                              ),
                        Component.translatable("selectWorld.recreate.customized.title"),
                        Component.translatable("selectWorld.recreate.customized.text"),
                        CommonComponents.GUI_PROCEED,
                        CommonComponents.GUI_CANCEL
                     )
                  );
            } else {
               this.minecraft.setScreen(CreateWorldScreen.createFromExisting(this.minecraft, this.list::returnToScreen, $$2, $$3, $$4));
            }
         } catch (ContentValidationException var8) {
            WorldSelectionList.LOGGER.warn("{}", var8.getMessage());
            this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(this.screen)));
         } catch (Exception var9) {
            WorldSelectionList.LOGGER.error("Unable to recreate world", var9);
            this.minecraft
               .setScreen(
                  new AlertScreen(
                     () -> this.minecraft.setScreen(this.screen),
                     Component.translatable("selectWorld.recreate.error.title"),
                     Component.translatable("selectWorld.recreate.error.text")
                  )
               );
         }
      }

      private void queueLoadScreen() {
         this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.data_read")));
      }

      private void loadIcon() {
         boolean $$0 = this.iconFile != null && Files.isRegularFile(this.iconFile, new LinkOption[0]);
         if ($$0) {
            try {
               InputStream $$1 = Files.newInputStream(this.iconFile);

               try {
                  this.icon.upload(NativeImage.read($$1));
               } catch (Throwable var6) {
                  if ($$1 != null) {
                     try {
                        $$1.close();
                     } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                     }
                  }

                  throw var6;
               }

               if ($$1 != null) {
                  $$1.close();
               }
            } catch (Throwable var7) {
               WorldSelectionList.LOGGER.error("Invalid icon for world {}", this.summary.getLevelId(), var7);
               this.iconFile = null;
            }
         } else {
            this.icon.clear();
         }
      }

      @Override
      public void close() {
         if (!this.icon.isClosed()) {
            this.icon.close();
         }
      }

      public String getLevelName() {
         return this.summary.getLevelName();
      }

      @Override
      public LevelSummary getLevelSummary() {
         return this.summary;
      }
   }
}
