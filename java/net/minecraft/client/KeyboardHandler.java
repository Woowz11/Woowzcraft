package net.minecraft.client;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.ClipboardManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.VersionCommand;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class KeyboardHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int DEBUG_CRASH_TIME = 10000;
   private final Minecraft minecraft;
   private final ClipboardManager clipboardManager = new ClipboardManager();
   private long debugCrashKeyTime = -1L;
   private long debugCrashKeyReportedTime = -1L;
   private long debugCrashKeyReportedCount = -1L;
   private boolean handledDebugKey;

   public KeyboardHandler(Minecraft $$0) {
      this.minecraft = $$0;
   }

   private boolean handleChunkDebugKeys(KeyEvent $$0) {
      switch($$0.key()) {
         case 69:
            if (this.minecraft.player == null) {
               return false;
            }

            boolean $$1 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_PATHS);
            this.debugFeedbackFormatted("SectionPath: {0}", $$1 ? "shown" : "hidden");
            return true;
         case 70:
            boolean $$3 = FogRenderer.toggleFog();
            this.debugFeedbackFormatted("Fog: {0}", $$3 ? "enabled" : "disabled");
            return true;
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 77:
         case 78:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         default:
            return false;
         case 76:
            this.minecraft.smartCull = !this.minecraft.smartCull;
            this.debugFeedbackFormatted("SmartCull: {0}", this.minecraft.smartCull ? "enabled" : "disabled");
            return true;
         case 79:
            if (this.minecraft.player == null) {
               return false;
            }

            boolean $$2 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_OCTREE);
            this.debugFeedbackFormatted("Frustum culling Octree: {0}", $$2 ? "enabled" : "disabled");
            return true;
         case 85:
            if ($$0.hasShiftDown()) {
               this.minecraft.levelRenderer.killFrustum();
               this.debugFeedbackFormatted("Killed frustum");
            } else {
               this.minecraft.levelRenderer.captureFrustum();
               this.debugFeedbackFormatted("Captured frustum");
            }

            return true;
         case 86:
            if (this.minecraft.player == null) {
               return false;
            }

            boolean $$4 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_VISIBILITY);
            this.debugFeedbackFormatted("SectionVisibility: {0}", $$4 ? "enabled" : "disabled");
            return true;
         case 87:
            this.minecraft.wireframe = !this.minecraft.wireframe;
            this.debugFeedbackFormatted("WireFrame: {0}", this.minecraft.wireframe ? "enabled" : "disabled");
            return true;
      }
   }

   private void showDebugChat(Component $$0) {
      this.minecraft.gui.getChat().addMessage($$0);
      this.minecraft.getNarrator().saySystemQueued($$0);
   }

   private static Component decorateDebugComponent(ChatFormatting $$0, Component $$1) {
      return Component.empty().append(Component.translatable("debug.prefix").withStyle($$0, ChatFormatting.BOLD)).append(CommonComponents.SPACE).append($$1);
   }

   private void debugWarningComponent(Component $$0) {
      this.showDebugChat(decorateDebugComponent(ChatFormatting.RED, $$0));
   }

   private void debugFeedbackComponent(Component $$0) {
      this.showDebugChat(decorateDebugComponent(ChatFormatting.YELLOW, $$0));
   }

   private void debugFeedbackTranslated(String $$0) {
      this.debugFeedbackComponent(Component.translatable($$0));
   }

   private void debugFeedbackFormatted(String $$0, Object... $$1) {
      this.debugFeedbackComponent(Component.literal(MessageFormat.format($$0, $$1)));
   }

   private boolean handleDebugKeys(KeyEvent $$0) {
      if (this.debugCrashKeyTime > 0L && this.debugCrashKeyTime < Util.getMillis() - 100L) {
         return true;
      } else if (SharedConstants.DEBUG_HOTKEYS && this.handleChunkDebugKeys($$0)) {
         return true;
      } else {
         if (SharedConstants.DEBUG_FEATURE_COUNT) {
            switch($$0.key()) {
               case 76:
                  FeatureCountTracker.logCounts();
                  return true;
               case 82:
                  FeatureCountTracker.clearCounts();
                  return true;
            }
         }

         switch($$0.key()) {
            case 49:
               this.minecraft.getDebugOverlay().toggleProfilerChart();
               return true;
            case 50:
               this.minecraft.getDebugOverlay().toggleFpsCharts();
               return true;
            case 51:
               this.minecraft.getDebugOverlay().toggleNetworkCharts();
               return true;
            case 65:
               this.minecraft.levelRenderer.allChanged();
               this.debugFeedbackTranslated("debug.reload_chunks.message");
               return true;
            case 66:
               if (this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
                  boolean $$1 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
                  this.debugFeedbackTranslated($$1 ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
                  return true;
               }

               return false;
            case 67:
               if (this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
                  ClientPacketListener $$7 = this.minecraft.player.connection;
                  if ($$7 == null) {
                     return false;
                  }

                  this.debugFeedbackTranslated("debug.copy_location.message");
                  this.setClipboard(
                     String.format(
                        Locale.ROOT,
                        "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f",
                        this.minecraft.player.level().dimension().location(),
                        this.minecraft.player.getX(),
                        this.minecraft.player.getY(),
                        this.minecraft.player.getZ(),
                        this.minecraft.player.getYRot(),
                        this.minecraft.player.getXRot()
                     )
                  );
                  return true;
               }

               return false;
            case 68:
               if (this.minecraft.gui != null) {
                  this.minecraft.gui.getChat().clearMessages(false);
               }

               return true;
            case 71:
               if (this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
                  boolean $$2 = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_BORDERS);
                  this.debugFeedbackTranslated($$2 ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
                  return true;
               }

               return false;
            case 72:
               this.minecraft.options.advancedItemTooltips = !this.minecraft.options.advancedItemTooltips;
               this.debugFeedbackTranslated(this.minecraft.options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
               this.minecraft.options.save();
               return true;
            case 73:
               if (this.minecraft.player != null && !this.minecraft.player.isReducedDebugInfo()) {
                  this.copyRecreateCommand(this.minecraft.player.hasPermissions(2), !$$0.hasShiftDown());
               }

               return true;
            case 76:
               if (this.minecraft.debugClientMetricsStart(this::debugFeedbackComponent)) {
                  this.debugFeedbackComponent(Component.translatable("debug.profiling.start", 10));
               }

               return true;
            case 78:
               if (this.minecraft.player == null || !this.minecraft.player.hasPermissions(2)) {
                  this.debugFeedbackTranslated("debug.creative_spectator.error");
               } else if (!this.minecraft.player.isSpectator()) {
                  this.minecraft.player.connection.send(new ServerboundChangeGameModePacket(GameType.SPECTATOR));
               } else {
                  GameType $$3 = MoreObjects.firstNonNull(this.minecraft.gameMode.getPreviousPlayerMode(), GameType.CREATIVE);
                  this.minecraft.player.connection.send(new ServerboundChangeGameModePacket($$3));
               }

               return true;
            case 80:
               this.minecraft.options.pauseOnLostFocus = !this.minecraft.options.pauseOnLostFocus;
               this.minecraft.options.save();
               this.debugFeedbackTranslated(this.minecraft.options.pauseOnLostFocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
               return true;
            case 81:
               this.debugFeedbackTranslated("debug.help.message");
               this.showDebugChat(Component.translatable("debug.reload_chunks.help"));
               this.showDebugChat(Component.translatable("debug.show_hitboxes.help"));
               this.showDebugChat(Component.translatable("debug.copy_location.help"));
               this.showDebugChat(Component.translatable("debug.clear_chat.help"));
               this.showDebugChat(Component.translatable("debug.chunk_boundaries.help"));
               this.showDebugChat(Component.translatable("debug.advanced_tooltips.help"));
               this.showDebugChat(Component.translatable("debug.inspect.help"));
               this.showDebugChat(Component.translatable("debug.profiling.help"));
               this.showDebugChat(Component.translatable("debug.creative_spectator.help"));
               this.showDebugChat(Component.translatable("debug.pause_focus.help"));
               this.showDebugChat(Component.translatable("debug.help.help"));
               this.showDebugChat(Component.translatable("debug.dump_dynamic_textures.help"));
               this.showDebugChat(Component.translatable("debug.reload_resourcepacks.help"));
               this.showDebugChat(Component.translatable("debug.version.help"));
               this.showDebugChat(Component.translatable("debug.pause.help"));
               this.showDebugChat(Component.translatable("debug.gamemodes.help"));
               this.showDebugChat(Component.translatable("debug.options.help"));
               return true;
            case 83:
               Path $$4 = this.minecraft.gameDirectory.toPath().toAbsolutePath();
               Path $$5 = TextureUtil.getDebugTexturePath($$4);
               this.minecraft.getTextureManager().dumpAllSheets($$5);
               Component $$6 = Component.literal($$4.relativize($$5).toString())
                  .withStyle(ChatFormatting.UNDERLINE)
                  .withStyle($$1x -> $$1x.withClickEvent(new ClickEvent.OpenFile($$5)));
               this.debugFeedbackComponent(Component.translatable("debug.dump_dynamic_textures", $$6));
               return true;
            case 84:
               this.debugFeedbackTranslated("debug.reload_resourcepacks.message");
               this.minecraft.reloadResourcePacks();
               return true;
            case 86:
               this.debugFeedbackTranslated("debug.version.header");
               VersionCommand.dumpVersion(this::showDebugChat);
               return true;
            case 293:
               if (!this.minecraft.canSwitchGameMode() || !this.minecraft.player.hasPermissions(2)) {
                  this.debugFeedbackTranslated("debug.gamemodes.error");
               } else if (!(this.minecraft.screen instanceof WinScreen)) {
                  this.minecraft.setScreen(new GameModeSwitcherScreen());
               }

               return true;
            case 295:
               if (this.minecraft.screen instanceof DebugOptionsScreen) {
                  this.minecraft.screen.onClose();
               } else if (this.minecraft.canInterruptScreen()) {
                  if (this.minecraft.screen != null) {
                     this.minecraft.screen.onClose();
                  }

                  this.minecraft.setScreen(new DebugOptionsScreen());
               }

               return true;
            default:
               return false;
         }
      }
   }

   private void copyRecreateCommand(boolean $$0, boolean $$1) {
      HitResult $$2 = this.minecraft.hitResult;
      if ($$2 != null) {
         switch($$2.getType()) {
            case BLOCK:
               BlockPos $$3 = ((BlockHitResult)$$2).getBlockPos();
               Level $$4 = this.minecraft.player.level();
               BlockState $$5 = $$4.getBlockState($$3);
               if ($$0) {
                  if ($$1) {
                     this.minecraft.player.connection.getDebugQueryHandler().queryBlockEntityTag($$3, $$2x -> {
                        this.copyCreateBlockCommand($$5, $$3, $$2x);
                        this.debugFeedbackTranslated("debug.inspect.server.block");
                     });
                  } else {
                     BlockEntity $$6 = $$4.getBlockEntity($$3);
                     CompoundTag $$7 = $$6 != null ? $$6.saveWithoutMetadata($$4.registryAccess()) : null;
                     this.copyCreateBlockCommand($$5, $$3, $$7);
                     this.debugFeedbackTranslated("debug.inspect.client.block");
                  }
               } else {
                  this.copyCreateBlockCommand($$5, $$3, null);
                  this.debugFeedbackTranslated("debug.inspect.client.block");
               }
               break;
            case ENTITY:
               Entity $$8 = ((EntityHitResult)$$2).getEntity();
               ResourceLocation $$9 = BuiltInRegistries.ENTITY_TYPE.getKey($$8.getType());
               if ($$0) {
                  if ($$1) {
                     this.minecraft.player.connection.getDebugQueryHandler().queryEntityTag($$8.getId(), $$2x -> {
                        this.copyCreateEntityCommand($$9, $$8.position(), $$2x);
                        this.debugFeedbackTranslated("debug.inspect.server.entity");
                     });
                  } else {
                     try (ProblemReporter.ScopedCollector $$10 = new ProblemReporter.ScopedCollector($$8.problemPath(), LOGGER)) {
                        TagValueOutput $$11 = TagValueOutput.createWithContext($$10, $$8.registryAccess());
                        $$8.saveWithoutId($$11);
                        this.copyCreateEntityCommand($$9, $$8.position(), $$11.buildResult());
                     }

                     this.debugFeedbackTranslated("debug.inspect.client.entity");
                  }
               } else {
                  this.copyCreateEntityCommand($$9, $$8.position(), null);
                  this.debugFeedbackTranslated("debug.inspect.client.entity");
               }
         }
      }
   }

   private void copyCreateBlockCommand(BlockState $$0, BlockPos $$1, @Nullable CompoundTag $$2) {
      StringBuilder $$3 = new StringBuilder(BlockStateParser.serialize($$0));
      if ($$2 != null) {
         $$3.append($$2);
      }

      String $$4 = String.format(Locale.ROOT, "/setblock %d %d %d %s", $$1.getX(), $$1.getY(), $$1.getZ(), $$3);
      this.setClipboard($$4);
   }

   private void copyCreateEntityCommand(ResourceLocation $$0, Vec3 $$1, @Nullable CompoundTag $$2) {
      String $$4;
      if ($$2 != null) {
         $$2.remove("UUID");
         $$2.remove("Pos");
         String $$3 = NbtUtils.toPrettyComponent($$2).getString();
         $$4 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f %s", $$0, $$1.x, $$1.y, $$1.z, $$3);
      } else {
         $$4 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f", $$0, $$1.x, $$1.y, $$1.z);
      }

      this.setClipboard($$4);
   }

   private void keyPress(long $$0, int $$1, KeyEvent $$2) {
      Window $$3 = this.minecraft.getWindow();
      if ($$0 == $$3.handle()) {
         this.minecraft.getFramerateLimitTracker().onInputReceived();
         boolean $$4 = InputConstants.isKeyDown($$3, 292);
         if (this.debugCrashKeyTime > 0L) {
            if (!InputConstants.isKeyDown($$3, 67) || !$$4) {
               this.debugCrashKeyTime = -1L;
            }
         } else if (InputConstants.isKeyDown($$3, 67) && $$4) {
            this.handledDebugKey = true;
            this.debugCrashKeyTime = Util.getMillis();
            this.debugCrashKeyReportedTime = Util.getMillis();
            this.debugCrashKeyReportedCount = 0L;
         }

         Screen $$5 = this.minecraft.screen;
         if ($$5 != null) {
            switch($$2.key()) {
               case 258:
                  this.minecraft.setLastInputType(InputType.KEYBOARD_TAB);
               case 259:
               case 260:
               case 261:
               default:
                  break;
               case 262:
               case 263:
               case 264:
               case 265:
                  this.minecraft.setLastInputType(InputType.KEYBOARD_ARROW);
            }
         }

         if ($$1 == 1 && (!(this.minecraft.screen instanceof KeyBindsScreen) || ((KeyBindsScreen)$$5).lastKeySelection <= Util.getMillis() - 20L)) {
            if (this.minecraft.options.keyFullscreen.matches($$2)) {
               $$3.toggleFullScreen();
               boolean $$6 = $$3.isFullscreen();
               this.minecraft.options.fullscreen().set($$6);
               this.minecraft.options.save();
               Screen var22 = this.minecraft.screen;
               if (var22 instanceof VideoSettingsScreen $$7) {
                  $$7.updateFullscreenButton($$6);
               }

               return;
            }

            if (this.minecraft.options.keyScreenshot.matches($$2)) {
               if ($$2.hasControlDown() && SharedConstants.DEBUG_PANORAMA_SCREENSHOT) {
                  this.showDebugChat(this.minecraft.grabPanoramixScreenshot(this.minecraft.gameDirectory));
               } else {
                  Screenshot.grab(
                     this.minecraft.gameDirectory, this.minecraft.getMainRenderTarget(), $$0x -> this.minecraft.execute(() -> this.showDebugChat($$0x))
                  );
               }

               return;
            }
         }

         if ($$1 != 0) {
            boolean $$8 = $$5 == null || !($$5.getFocused() instanceof EditBox) || !((EditBox)$$5.getFocused()).canConsumeInput();
            if ($$8) {
               if ($$2.hasControlDown() && $$2.key() == 66 && this.minecraft.getNarrator().isActive() && this.minecraft.options.narratorHotkey().get()) {
                  boolean $$9 = this.minecraft.options.narrator().get() == NarratorStatus.OFF;
                  this.minecraft.options.narrator().set(NarratorStatus.byId(((NarratorStatus)this.minecraft.options.narrator().get()).getId() + 1));
                  this.minecraft.options.save();
                  if ($$5 != null) {
                     $$5.updateNarratorStatus($$9);
                  }
               }

               LocalPlayer var17 = this.minecraft.player;
            }
         }

         if ($$5 != null) {
            try {
               if ($$1 != 1 && $$1 != 2) {
                  if ($$1 == 0 && $$5.keyReleased($$2)) {
                     return;
                  }
               } else {
                  $$5.afterKeyboardAction();
                  if ($$5.keyPressed($$2)) {
                     if (this.minecraft.screen == null) {
                        InputConstants.Key $$10 = InputConstants.getKey($$2);
                        KeyMapping.set($$10, false);
                     }

                     return;
                  }
               }
            } catch (Throwable var13) {
               CrashReport $$12 = CrashReport.forThrowable(var13, "keyPressed event handler");
               $$5.fillCrashDetails($$12);
               CrashReportCategory $$13 = $$12.addCategory("Key");
               $$13.setDetail("Key", $$2.key());
               $$13.setDetail("Scancode", $$2.scancode());
               $$13.setDetail("Mods", $$2.modifiers());
               throw new ReportedException($$12);
            }
         }

         InputConstants.Key $$14;
         boolean $$15;
         boolean var10000;
         label164: {
            $$14 = InputConstants.getKey($$2);
            $$15 = this.minecraft.screen == null;
            if (!$$15) {
               Screen $$19 = this.minecraft.screen;
               if ((!($$19 instanceof PauseScreen $$16) || $$16.showsPauseMenu()) && !(this.minecraft.screen instanceof GameModeSwitcherScreen)) {
                  var10000 = false;
                  break label164;
               }
            }

            var10000 = true;
         }

         boolean $$17 = var10000;
         if ($$1 == 0) {
            KeyMapping.set($$14, false);
            if ($$2.key() == 292) {
               if (this.handledDebugKey) {
                  this.handledDebugKey = false;
               } else {
                  this.minecraft.debugEntries.toggleF3Visible();
               }
            }
         } else {
            boolean $$18 = false;
            if ($$17 && $$2.isEscape()) {
               this.minecraft.pauseGame($$4);
               $$18 = $$4;
            } else if ($$4) {
               $$18 = this.handleDebugKeys($$2);
            } else if ($$17 && $$2.key() == 290) {
               this.minecraft.options.hideGui = !this.minecraft.options.hideGui;
            } else if ($$17 && $$2.key() == 293) {
               this.minecraft.gameRenderer.togglePostEffect();
            }

            this.handledDebugKey |= $$18;
            if (this.minecraft.getDebugOverlay().showProfilerChart() && !$$4) {
               int $$19 = $$2.getDigit();
               if ($$19 != -1) {
                  this.minecraft.getDebugOverlay().getProfilerPieChart().profilerPieChartKeyPress($$19);
               }
            }

            if ($$15) {
               if ($$18) {
                  KeyMapping.set($$14, false);
               } else {
                  KeyMapping.set($$14, true);
                  KeyMapping.click($$14);
               }
            }
         }
      }
   }

   private void charTyped(long $$0, CharacterEvent $$1) {
      if ($$0 == this.minecraft.getWindow().handle()) {
         Screen $$2 = this.minecraft.screen;
         if ($$2 != null && this.minecraft.getOverlay() == null) {
            try {
               $$2.charTyped($$1);
            } catch (Throwable var8) {
               CrashReport $$4 = CrashReport.forThrowable(var8, "charTyped event handler");
               $$2.fillCrashDetails($$4);
               CrashReportCategory $$5 = $$4.addCategory("Key");
               $$5.setDetail("Codepoint", $$1.codepoint());
               $$5.setDetail("Mods", $$1.modifiers());
               throw new ReportedException($$4);
            }
         }
      }
   }

   public void setup(Window $$0) {
      InputConstants.setupKeyboardCallbacks($$0, ($$0x, $$1, $$2, $$3, $$4) -> {
         KeyEvent $$5 = new KeyEvent($$1, $$2, $$4);
         this.minecraft.execute(() -> this.keyPress($$0x, $$3, $$5));
      }, ($$0x, $$1, $$2) -> {
         CharacterEvent $$3 = new CharacterEvent($$1, $$2);
         this.minecraft.execute(() -> this.charTyped($$0x, $$3));
      });
   }

   public String getClipboard() {
      return this.clipboardManager.getClipboard(this.minecraft.getWindow(), ($$0, $$1) -> {
         if ($$0 != 65545) {
            this.minecraft.getWindow().defaultErrorCallback($$0, $$1);
         }
      });
   }

   public void setClipboard(String $$0) {
      if (!$$0.isEmpty()) {
         this.clipboardManager.setClipboard(this.minecraft.getWindow(), $$0);
      }
   }

   public void tick() {
      if (this.debugCrashKeyTime > 0L) {
         long $$0 = Util.getMillis();
         long $$1 = 10000L - ($$0 - this.debugCrashKeyTime);
         long $$2 = $$0 - this.debugCrashKeyReportedTime;
         if ($$1 < 0L) {
            if (this.minecraft.hasControlDown()) {
               Blaze3D.youJustLostTheGame();
            }

            String $$3 = "Manually triggered debug crash";
            CrashReport $$4 = new CrashReport("Manually triggered debug crash", new Throwable("Manually triggered debug crash"));
            CrashReportCategory $$5 = $$4.addCategory("Manual crash details");
            NativeModuleLister.addCrashSection($$5);
            throw new ReportedException($$4);
         }

         if ($$2 >= 1000L) {
            if (this.debugCrashKeyReportedCount == 0L) {
               this.debugFeedbackTranslated("debug.crash.message");
            } else {
               this.debugWarningComponent(Component.translatable("debug.crash.warning", Mth.ceil((float)$$1 / 1000.0F)));
            }

            this.debugCrashKeyReportedTime = $$0;
            ++this.debugCrashKeyReportedCount;
         }
      }
   }
}
