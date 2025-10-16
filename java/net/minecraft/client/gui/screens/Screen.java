package net.minecraft.client.gui.screens;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.lang.runtime.SwitchBootstraps;
import java.net.URI;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.TabOrderedElement;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.slf4j.Logger;

public abstract class Screen extends AbstractContainerEventHandler implements Renderable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component USAGE_NARRATION = Component.translatable("narrator.screen.usage");
   public static final ResourceLocation MENU_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/menu_background.png");
   public static final ResourceLocation HEADER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/header_separator.png");
   public static final ResourceLocation FOOTER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/footer_separator.png");
   private static final ResourceLocation INWORLD_MENU_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/inworld_menu_background.png");
   public static final ResourceLocation INWORLD_HEADER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/inworld_header_separator.png");
   public static final ResourceLocation INWORLD_FOOTER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/inworld_footer_separator.png");
   protected static final float FADE_IN_TIME = 2000.0F;
   protected final Component title;
   private final List<GuiEventListener> children = Lists.<GuiEventListener>newArrayList();
   private final List<NarratableEntry> narratables = Lists.<NarratableEntry>newArrayList();
   @Nullable
   protected Minecraft minecraft;
   private boolean initialized;
   public int width;
   public int height;
   private final List<Renderable> renderables = Lists.<Renderable>newArrayList();
   protected Font font;
   private static final long NARRATE_SUPPRESS_AFTER_INIT_TIME = TimeUnit.SECONDS.toMillis(2L);
   private static final long NARRATE_DELAY_NARRATOR_ENABLED = NARRATE_SUPPRESS_AFTER_INIT_TIME;
   private static final long NARRATE_DELAY_MOUSE_MOVE = 750L;
   private static final long NARRATE_DELAY_MOUSE_ACTION = 200L;
   private static final long NARRATE_DELAY_KEYBOARD_ACTION = 200L;
   private final ScreenNarrationCollector narrationState = new ScreenNarrationCollector();
   private long narrationSuppressTime = Long.MIN_VALUE;
   private long nextNarrationTime = Long.MAX_VALUE;
   @Nullable
   protected CycleButton<NarratorStatus> narratorButton;
   @Nullable
   private NarratableEntry lastNarratable;
   protected final Executor screenExecutor = $$0x -> this.minecraft.execute(() -> {
         if (this.minecraft.screen == this) {
            $$0x.run();
         }
      });

   protected Screen(Component $$0) {
      this.title = $$0;
   }

   public Component getTitle() {
      return this.title;
   }

   public Component getNarrationMessage() {
      return this.getTitle();
   }

   public final void renderWithTooltipAndSubtitles(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      $$0.nextStratum();
      this.renderBackground($$0, $$1, $$2, $$3);
      $$0.nextStratum();
      this.render($$0, $$1, $$2, $$3);
      $$0.renderDeferredElements();
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      for(Renderable $$4 : this.renderables) {
         $$4.render($$0, $$1, $$2, $$3);
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.isEscape() && this.shouldCloseOnEsc()) {
         this.onClose();
         return true;
      } else if (super.keyPressed($$0)) {
         return true;
      } else {
         FocusNavigationEvent $$1 = (FocusNavigationEvent)(switch($$0.key()) {
            case 258 -> this.createTabEvent(!$$0.hasShiftDown());
            default -> null;
            case 262 -> this.createArrowEvent(ScreenDirection.RIGHT);
            case 263 -> this.createArrowEvent(ScreenDirection.LEFT);
            case 264 -> this.createArrowEvent(ScreenDirection.DOWN);
            case 265 -> this.createArrowEvent(ScreenDirection.UP);
         });
         if ($$1 != null) {
            ComponentPath $$2 = super.nextFocusPath($$1);
            if ($$2 == null && $$1 instanceof FocusNavigationEvent.TabNavigation) {
               this.clearFocus();
               $$2 = super.nextFocusPath($$1);
            }

            if ($$2 != null) {
               this.changeFocus($$2);
            }
         }

         return false;
      }
   }

   private FocusNavigationEvent.TabNavigation createTabEvent(boolean $$0) {
      return new FocusNavigationEvent.TabNavigation($$0);
   }

   private FocusNavigationEvent.ArrowNavigation createArrowEvent(ScreenDirection $$0) {
      return new FocusNavigationEvent.ArrowNavigation($$0);
   }

   protected void setInitialFocus() {
      if (this.minecraft.getLastInputType().isKeyboard()) {
         FocusNavigationEvent.TabNavigation $$0 = new FocusNavigationEvent.TabNavigation(true);
         ComponentPath $$1 = super.nextFocusPath($$0);
         if ($$1 != null) {
            this.changeFocus($$1);
         }
      }
   }

   protected void setInitialFocus(GuiEventListener $$0) {
      ComponentPath $$1 = ComponentPath.path(this, $$0.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
      if ($$1 != null) {
         this.changeFocus($$1);
      }
   }

   public void clearFocus() {
      ComponentPath $$0 = this.getCurrentFocusPath();
      if ($$0 != null) {
         $$0.applyFocus(false);
      }
   }

   @VisibleForTesting
   protected void changeFocus(ComponentPath $$0) {
      this.clearFocus();
      $$0.applyFocus(true);
   }

   public boolean shouldCloseOnEsc() {
      return true;
   }

   public void onClose() {
      this.minecraft.setScreen(null);
   }

   protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T $$0) {
      this.renderables.add($$0);
      return this.addWidget($$0);
   }

   protected <T extends Renderable> T addRenderableOnly(T $$0) {
      this.renderables.add($$0);
      return $$0;
   }

   protected <T extends GuiEventListener & NarratableEntry> T addWidget(T $$0) {
      this.children.add($$0);
      this.narratables.add($$0);
      return $$0;
   }

   protected void removeWidget(GuiEventListener $$0) {
      if ($$0 instanceof Renderable) {
         this.renderables.remove((Renderable)$$0);
      }

      if ($$0 instanceof NarratableEntry) {
         this.narratables.remove((NarratableEntry)$$0);
      }

      if (this.getFocused() == $$0) {
         this.clearFocus();
      }

      this.children.remove($$0);
   }

   protected void clearWidgets() {
      this.renderables.clear();
      this.children.clear();
      this.narratables.clear();
   }

   public static List<Component> getTooltipFromItem(Minecraft $$0, ItemStack $$1) {
      return $$1.getTooltipLines(
         Item.TooltipContext.of($$0.level), $$0.player, $$0.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
      );
   }

   protected void insertText(String $$0, boolean $$1) {
   }

   public boolean handleComponentClicked(Style $$0) {
      ClickEvent $$1 = $$0.getClickEvent();
      if (this.minecraft.hasShiftDown()) {
         if ($$0.getInsertion() != null) {
            this.insertText($$0.getInsertion(), false);
         }
      } else if ($$1 != null) {
         this.handleClickEvent(this.minecraft, $$1);
         return true;
      }

      return false;
   }

   protected void handleClickEvent(Minecraft $$0, ClickEvent $$1) {
      defaultHandleGameClickEvent($$1, $$0, this);
   }

   protected static void defaultHandleGameClickEvent(ClickEvent $$0, Minecraft $$1, @Nullable Screen $$2) {
      LocalPlayer $$3 = (LocalPlayer)Objects.requireNonNull($$1.player, "Player not available");
      Objects.requireNonNull($$0);
      byte var5 = 0;
      switch(SwitchBootstraps.typeSwitch<"typeSwitch",ClickEvent.RunCommand,ClickEvent.ShowDialog,ClickEvent.Custom>($$0, var5)) {
         case 0:
            ClickEvent.RunCommand var6 = (ClickEvent.RunCommand)$$0;
            ClickEvent.RunCommand var10000 = var6;

            try {
               var12 = var10000.command();
            } catch (Throwable var10) {
               throw new MatchException(var10.toString(), var10);
            }

            String var11 = var12;
            clickCommandAction($$3, var11, $$2);
            break;
         case 1:
            ClickEvent.ShowDialog $$5 = (ClickEvent.ShowDialog)$$0;
            $$3.connection.showDialog($$5.dialog(), $$2);
            break;
         case 2:
            ClickEvent.Custom $$6 = (ClickEvent.Custom)$$0;
            $$3.connection.send(new ServerboundCustomClickActionPacket($$6.id(), $$6.payload()));
            if ($$1.screen != $$2) {
               $$1.setScreen($$2);
            }
            break;
         default:
            defaultHandleClickEvent($$0, $$1, $$2);
      }
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   protected static void defaultHandleClickEvent(ClickEvent $$0, Minecraft $$1, @Nullable Screen $$2) {
      boolean var21;
      label49: {
         Objects.requireNonNull($$0);
         byte var5 = 0;
         Throwable var19;
         switch(SwitchBootstraps.typeSwitch<"typeSwitch",ClickEvent.OpenUrl,ClickEvent.OpenFile,ClickEvent.SuggestCommand,ClickEvent.CopyToClipboard>(
            $$0, var5
         )) {
            case 0:
               ClickEvent.OpenUrl var6 = (ClickEvent.OpenUrl)$$0;
               ClickEvent.OpenUrl var24 = var6;

               try {
                  var25 = var24.uri();
               } catch (Throwable var16) {
                  var19 = var16;
                  boolean var27 = false;
                  break;
               }

               URI var17 = var25;
               clickUrlAction($$1, $$2, var17);
               var21 = false;
               break label49;
            case 1:
               ClickEvent.OpenFile $$4 = (ClickEvent.OpenFile)$$0;
               Util.getPlatform().openFile($$4.file());
               var21 = true;
               break label49;
            case 2:
               ClickEvent.SuggestCommand var9 = (ClickEvent.SuggestCommand)$$0;
               ClickEvent.SuggestCommand var22 = var9;

               try {
                  var23 = var22.command();
               } catch (Throwable var15) {
                  var19 = var15;
                  boolean var26 = false;
                  break;
               }

               String var18 = var23;
               if ($$2 != null) {
                  $$2.insertText(var18, true);
               }

               var21 = true;
               break label49;
            case 3:
               ClickEvent.CopyToClipboard var11 = (ClickEvent.CopyToClipboard)$$0;
               ClickEvent.CopyToClipboard var10000 = var11;

               try {
                  var20 = var10000.value();
               } catch (Throwable var14) {
                  var19 = var14;
                  boolean var10001 = false;
                  break;
               }

               String var13 = var20;
               $$1.keyboardHandler.setClipboard(var13);
               var21 = true;
               break label49;
            default:
               LOGGER.error("Don't know how to handle {}", $$0);
               var21 = true;
               break label49;
         }

         Throwable var4 = var19;
         throw new MatchException(var4.toString(), var4);
      }

      boolean $$7 = var21;
      if ($$7 && $$1.screen != $$2) {
         $$1.setScreen($$2);
      }
   }

   protected static boolean clickUrlAction(Minecraft $$0, @Nullable Screen $$1, URI $$2) {
      if (!$$0.options.chatLinks().get()) {
         return false;
      } else {
         if ($$0.options.chatLinksPrompt().get()) {
            $$0.setScreen(new ConfirmLinkScreen($$3 -> {
               if ($$3) {
                  Util.getPlatform().openUri($$2);
               }

               $$0.setScreen($$1);
            }, $$2.toString(), false));
         } else {
            Util.getPlatform().openUri($$2);
         }

         return true;
      }
   }

   protected static void clickCommandAction(LocalPlayer $$0, String $$1, @Nullable Screen $$2) {
      $$0.connection.sendUnattendedCommand(Commands.trimOptionalPrefix($$1), $$2);
   }

   public final void init(Minecraft $$0, int $$1, int $$2) {
      this.minecraft = $$0;
      this.font = $$0.font;
      this.width = $$1;
      this.height = $$2;
      if (!this.initialized) {
         this.init();
         this.setInitialFocus();
      } else {
         this.repositionElements();
      }

      this.initialized = true;
      this.triggerImmediateNarration(false);
      if ($$0.getLastInputType().isKeyboard()) {
         this.setNarrationSuppressTime(Long.MAX_VALUE);
      } else {
         this.suppressNarration(NARRATE_SUPPRESS_AFTER_INIT_TIME);
      }
   }

   protected void rebuildWidgets() {
      this.clearWidgets();
      this.clearFocus();
      this.init();
      this.setInitialFocus();
   }

   protected void fadeWidgets(float $$0) {
      for(GuiEventListener $$1 : this.children()) {
         if ($$1 instanceof AbstractWidget $$2) {
            $$2.setAlpha($$0);
         }
      }
   }

   @Override
   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   protected void init() {
   }

   public void tick() {
   }

   public void removed() {
   }

   public void added() {
   }

   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (this.isInGameUi()) {
         this.renderTransparentBackground($$0);
      } else {
         if (this.minecraft.level == null) {
            this.renderPanorama($$0, $$3);
         }

         this.renderBlurredBackground($$0);
         this.renderMenuBackground($$0);
      }

      this.minecraft.gui.renderDeferredSubtitles();
   }

   protected void renderBlurredBackground(GuiGraphics $$0) {
      float $$1 = (float)this.minecraft.options.getMenuBackgroundBlurriness();
      if ($$1 >= 1.0F) {
         $$0.blurBeforeThisStratum();
      }
   }

   protected void renderPanorama(GuiGraphics $$0, float $$1) {
      this.minecraft.gameRenderer.getPanorama().render($$0, this.width, this.height, this.panoramaShouldSpin());
   }

   protected void renderMenuBackground(GuiGraphics $$0) {
      this.renderMenuBackground($$0, 0, 0, this.width, this.height);
   }

   protected void renderMenuBackground(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4) {
      renderMenuBackgroundTexture($$0, this.minecraft.level == null ? MENU_BACKGROUND : INWORLD_MENU_BACKGROUND, $$1, $$2, 0.0F, 0.0F, $$3, $$4);
   }

   public static void renderMenuBackgroundTexture(GuiGraphics $$0, ResourceLocation $$1, int $$2, int $$3, float $$4, float $$5, int $$6, int $$7) {
      int $$8 = 32;
      $$0.blit(RenderPipelines.GUI_TEXTURED, $$1, $$2, $$3, $$4, $$5, $$6, $$7, 32, 32);
   }

   public void renderTransparentBackground(GuiGraphics $$0) {
      $$0.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
   }

   public boolean isPauseScreen() {
      return true;
   }

   public boolean isInGameUi() {
      return false;
   }

   protected boolean panoramaShouldSpin() {
      return true;
   }

   public boolean isAllowedInPortal() {
      return this.isPauseScreen();
   }

   protected void repositionElements() {
      this.rebuildWidgets();
   }

   public void resize(Minecraft $$0, int $$1, int $$2) {
      this.width = $$1;
      this.height = $$2;
      this.repositionElements();
   }

   public void fillCrashDetails(CrashReport $$0) {
      CrashReportCategory $$1 = $$0.addCategory("Affected screen", 1);
      $$1.setDetail("Screen name", (CrashReportDetail<String>)(() -> this.getClass().getCanonicalName()));
   }

   protected boolean isValidCharacterForName(String $$0, int $$1, int $$2) {
      int $$3 = $$0.indexOf(58);
      int $$4 = $$0.indexOf(47);
      if ($$1 == 58) {
         return ($$4 == -1 || $$2 <= $$4) && $$3 == -1;
      } else if ($$1 == 47) {
         return $$2 > $$3;
      } else {
         return $$1 == 95 || $$1 == 45 || $$1 >= 97 && $$1 <= 122 || $$1 >= 48 && $$1 <= 57 || $$1 == 46;
      }
   }

   @Override
   public boolean isMouseOver(double $$0, double $$1) {
      return true;
   }

   public void onFilesDrop(List<Path> $$0) {
   }

   private void scheduleNarration(long $$0, boolean $$1) {
      this.nextNarrationTime = Util.getMillis() + $$0;
      if ($$1) {
         this.narrationSuppressTime = Long.MIN_VALUE;
      }
   }

   private void suppressNarration(long $$0) {
      this.setNarrationSuppressTime(Util.getMillis() + $$0);
   }

   private void setNarrationSuppressTime(long $$0) {
      this.narrationSuppressTime = $$0;
   }

   public void afterMouseMove() {
      this.scheduleNarration(750L, false);
   }

   public void afterMouseAction() {
      this.scheduleNarration(200L, true);
   }

   public void afterKeyboardAction() {
      this.scheduleNarration(200L, true);
   }

   private boolean shouldRunNarration() {
      return SharedConstants.DEBUG_UI_NARRATION || this.minecraft.getNarrator().isActive();
   }

   public void handleDelayedNarration() {
      if (this.shouldRunNarration()) {
         long $$0 = Util.getMillis();
         if ($$0 > this.nextNarrationTime && $$0 > this.narrationSuppressTime) {
            this.runNarration(true);
            this.nextNarrationTime = Long.MAX_VALUE;
         }
      }
   }

   public void triggerImmediateNarration(boolean $$0) {
      if (this.shouldRunNarration()) {
         this.runNarration($$0);
      }
   }

   private void runNarration(boolean $$0) {
      this.narrationState.update(this::updateNarrationState);
      String $$1 = this.narrationState.collectNarrationText(!$$0);
      if (!$$1.isEmpty()) {
         this.minecraft.getNarrator().saySystemNow($$1);
      }
   }

   protected boolean shouldNarrateNavigation() {
      return true;
   }

   protected void updateNarrationState(NarrationElementOutput $$0) {
      $$0.add(NarratedElementType.TITLE, this.getNarrationMessage());
      if (this.shouldNarrateNavigation()) {
         $$0.add(NarratedElementType.USAGE, USAGE_NARRATION);
      }

      this.updateNarratedWidget($$0);
   }

   protected void updateNarratedWidget(NarrationElementOutput $$0) {
      List<? extends NarratableEntry> $$1 = this.narratables
         .stream()
         .flatMap($$0x -> $$0x.getNarratables().stream())
         .filter(NarratableEntry::isActive)
         .sorted(Comparator.comparingInt(TabOrderedElement::getTabOrderGroup))
         .toList();
      Screen.NarratableSearchResult $$2 = findNarratableWidget($$1, this.lastNarratable);
      if ($$2 != null) {
         if ($$2.priority.isTerminal()) {
            this.lastNarratable = $$2.entry;
         }

         if ($$1.size() > 1) {
            $$0.add(NarratedElementType.POSITION, Component.translatable("narrator.position.screen", $$2.index + 1, $$1.size()));
            if ($$2.priority == NarratableEntry.NarrationPriority.FOCUSED) {
               $$0.add(NarratedElementType.USAGE, this.getUsageNarration());
            }
         }

         $$2.entry.updateNarration($$0.nest());
      }
   }

   protected Component getUsageNarration() {
      return Component.translatable("narration.component_list.usage");
   }

   @Nullable
   public static Screen.NarratableSearchResult findNarratableWidget(List<? extends NarratableEntry> $$0, @Nullable NarratableEntry $$1) {
      Screen.NarratableSearchResult $$2 = null;
      Screen.NarratableSearchResult $$3 = null;
      int $$4 = 0;

      for(int $$5 = $$0.size(); $$4 < $$5; ++$$4) {
         NarratableEntry $$6 = (NarratableEntry)$$0.get($$4);
         NarratableEntry.NarrationPriority $$7 = $$6.narrationPriority();
         if ($$7.isTerminal()) {
            if ($$6 != $$1) {
               return new Screen.NarratableSearchResult($$6, $$4, $$7);
            }

            $$3 = new Screen.NarratableSearchResult($$6, $$4, $$7);
         } else if ($$7.compareTo($$2 != null ? $$2.priority : NarratableEntry.NarrationPriority.NONE) > 0) {
            $$2 = new Screen.NarratableSearchResult($$6, $$4, $$7);
         }
      }

      return $$2 != null ? $$2 : $$3;
   }

   public void updateNarratorStatus(boolean $$0) {
      if ($$0) {
         this.scheduleNarration(NARRATE_DELAY_NARRATOR_ENABLED, false);
      }

      if (this.narratorButton != null) {
         this.narratorButton.setValue((NarratorStatus)this.minecraft.options.narrator().get());
      }
   }

   public Font getFont() {
      return this.font;
   }

   public boolean showsActiveEffects() {
      return false;
   }

   public boolean canInterruptWithAnotherScreen() {
      return this.shouldCloseOnEsc();
   }

   @Override
   public ScreenRectangle getRectangle() {
      return new ScreenRectangle(0, 0, this.width, this.height);
   }

   @Nullable
   public Music getBackgroundMusic() {
      return null;
   }

   public static record NarratableSearchResult(NarratableEntry entry, int index, NarratableEntry.NarrationPriority priority) {
      final NarratableEntry entry;
      final int index;
      final NarratableEntry.NarrationPriority priority;
   }
}
