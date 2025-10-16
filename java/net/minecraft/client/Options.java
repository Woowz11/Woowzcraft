package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.DataResult.Error;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundPreviewHandler;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

public class Options {
   static final Logger LOGGER = LogUtils.getLogger();
   static final Gson GSON = new Gson();
   private static final TypeToken<List<String>> LIST_OF_STRINGS_TYPE = new TypeToken<List<String>>() {
   };
   public static final int RENDER_DISTANCE_SHORT = 4;
   public static final int RENDER_DISTANCE_FAR = 12;
   public static final int RENDER_DISTANCE_REALLY_FAR = 16;
   public static final int RENDER_DISTANCE_EXTREME = 32;
   private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
   public static final String DEFAULT_SOUND_DEVICE = "";
   private static final Component ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND = Component.translatable("options.darkMojangStudiosBackgroundColor.tooltip");
   private final OptionInstance<Boolean> darkMojangStudiosBackground = OptionInstance.createBoolean(
      "options.darkMojangStudiosBackgroundColor", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND), false
   );
   private static final Component ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES = Component.translatable("options.hideLightningFlashes.tooltip");
   private final OptionInstance<Boolean> hideLightningFlash = OptionInstance.createBoolean(
      "options.hideLightningFlashes", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES), false
   );
   private static final Component ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS = Component.translatable("options.hideSplashTexts.tooltip");
   private final OptionInstance<Boolean> hideSplashTexts = OptionInstance.createBoolean(
      "options.hideSplashTexts", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS), false
   );
   private final OptionInstance<Double> sensitivity = new OptionInstance("options.sensitivity", OptionInstance.noTooltip(), ($$0x, $$1x) -> {
      if ($$1x == 0.0) {
         return genericValueLabel($$0x, Component.translatable("options.sensitivity.min"));
      } else {
         return $$1x == 1.0 ? genericValueLabel($$0x, Component.translatable("options.sensitivity.max")) : percentValueLabel($$0x, 2.0 * $$1x);
      }
   }, OptionInstance.UnitDouble.INSTANCE, 0.5, $$0x -> {
   });
   private final OptionInstance<Integer> renderDistance;
   private final OptionInstance<Integer> simulationDistance;
   private int serverRenderDistance = 0;
   private final OptionInstance<Double> entityDistanceScaling = new OptionInstance(
      "options.entityDistanceScaling",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      new OptionInstance.IntRange(2, 20).xmap($$0x -> (double)$$0x / 4.0, $$0x -> (int)($$0x * 4.0)),
      Codec.doubleRange(0.5, 5.0),
      1.0,
      $$0x -> {
      }
   );
   public static final int UNLIMITED_FRAMERATE_CUTOFF = 260;
   private final OptionInstance<Integer> framerateLimit = new OptionInstance(
      "options.framerateLimit",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> $$1x == 260
            ? genericValueLabel($$0x, Component.translatable("options.framerateLimit.max"))
            : genericValueLabel($$0x, Component.translatable("options.framerate", $$1x)),
      new OptionInstance.IntRange(1, 26).xmap($$0x -> $$0x * 10, $$0x -> $$0x / 10),
      Codec.intRange(10, 260),
      120,
      $$0x -> Minecraft.getInstance().getFramerateLimitTracker().setFramerateLimit($$0x)
   );
   private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED = Component.translatable("options.inactivityFpsLimit.minimized.tooltip");
   private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_AFK = Component.translatable("options.inactivityFpsLimit.afk.tooltip");
   private final OptionInstance<InactivityFpsLimit> inactivityFpsLimit = new OptionInstance<>(
      "options.inactivityFpsLimit",
      $$0x -> {
         return switch($$0x) {
            case MINIMIZED -> Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED);
            case AFK -> Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_AFK);
            default -> throw new MatchException(null, null);
         };
      },
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(InactivityFpsLimit.values()), InactivityFpsLimit.CODEC),
      InactivityFpsLimit.AFK,
      $$0x -> {
      }
   );
   private final OptionInstance<CloudStatus> cloudStatus = new OptionInstance<>(
      "options.renderClouds",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(
         Arrays.asList(CloudStatus.values()), Codec.withAlternative(CloudStatus.CODEC, Codec.BOOL, $$0x -> $$0x ? CloudStatus.FANCY : CloudStatus.OFF)
      ),
      CloudStatus.FANCY,
      $$0x -> {
      }
   );
   private final OptionInstance<Integer> cloudRange = new OptionInstance(
      "options.renderCloudsDistance",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> genericValueLabel($$0x, Component.translatable("options.chunks", $$1x)),
      new OptionInstance.IntRange(2, 128, true),
      128,
      $$0x -> Minecraft.getInstance().levelRenderer.getCloudRenderer().markForRebuild()
   );
   private static final Component GRAPHICS_TOOLTIP_FAST = Component.translatable("options.graphics.fast.tooltip");
   private static final Component GRAPHICS_TOOLTIP_FABULOUS = Component.translatable(
      "options.graphics.fabulous.tooltip", Component.translatable("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC)
   );
   private static final Component GRAPHICS_TOOLTIP_FANCY = Component.translatable("options.graphics.fancy.tooltip");
   private final OptionInstance<GraphicsStatus> graphicsMode = new OptionInstance<>(
      "options.graphics",
      $$0x -> {
         return switch($$0x) {
            case FANCY -> Tooltip.create(GRAPHICS_TOOLTIP_FANCY);
            case FAST -> Tooltip.create(GRAPHICS_TOOLTIP_FAST);
            case FABULOUS -> Tooltip.create(GRAPHICS_TOOLTIP_FABULOUS);
            default -> throw new MatchException(null, null);
         };
      },
      ($$0x, $$1x) -> {
         MutableComponent $$2xx = Component.translatable($$1x.getKey());
         return $$1x == GraphicsStatus.FABULOUS ? $$2xx.withStyle(ChatFormatting.ITALIC) : $$2xx;
      },
      new OptionInstance.AltEnum<>(
         Arrays.asList(GraphicsStatus.values()),
         (List<GraphicsStatus>)Stream.of(GraphicsStatus.values()).filter($$0x -> $$0x != GraphicsStatus.FABULOUS).collect(Collectors.toList()),
         () -> Minecraft.getInstance().isRunning() && Minecraft.getInstance().getGpuWarnlistManager().isSkippingFabulous(),
         ($$0x, $$1x) -> {
            Minecraft $$2xx = Minecraft.getInstance();
            GpuWarnlistManager $$3 = $$2xx.getGpuWarnlistManager();
            if ($$1x == GraphicsStatus.FABULOUS && $$3.willShowWarning()) {
               $$3.showWarning();
            } else {
               $$0x.set($$1x);
               $$2xx.levelRenderer.allChanged();
            }
         },
         Codec.INT.xmap(GraphicsStatus::byId, GraphicsStatus::getId)
      ),
      GraphicsStatus.FANCY,
      $$0x -> {
      }
   );
   private final OptionInstance<Boolean> ambientOcclusion = OptionInstance.createBoolean(
      "options.ao", true, $$0x -> Minecraft.getInstance().levelRenderer.allChanged()
   );
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE = Component.translatable("options.prioritizeChunkUpdates.none.tooltip");
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = Component.translatable("options.prioritizeChunkUpdates.byPlayer.tooltip");
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY = Component.translatable("options.prioritizeChunkUpdates.nearby.tooltip");
   private final OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates = new OptionInstance<>(
      "options.prioritizeChunkUpdates",
      $$0x -> {
         return switch($$0x) {
            case NONE -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NONE);
            case PLAYER_AFFECTED -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED);
            case NEARBY -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NEARBY);
            default -> throw new MatchException(null, null);
         };
      },
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(PrioritizeChunkUpdates.values()), Codec.INT.xmap(PrioritizeChunkUpdates::byId, PrioritizeChunkUpdates::getId)),
      PrioritizeChunkUpdates.NONE,
      $$0x -> {
      }
   );
   public List<String> resourcePacks = Lists.newArrayList();
   public List<String> incompatibleResourcePacks = Lists.newArrayList();
   private final OptionInstance<ChatVisiblity> chatVisibility = new OptionInstance<>(
      "options.chat.visibility",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(ChatVisiblity.values()), Codec.INT.xmap(ChatVisiblity::byId, ChatVisiblity::getId)),
      ChatVisiblity.FULL,
      $$0x -> {
      }
   );
   private final OptionInstance<Double> chatOpacity = new OptionInstance(
      "options.chat.opacity",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> percentValueLabel($$0x, $$1x * 0.9 + 0.1),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatLineSpacing = new OptionInstance(
      "options.chat.line_spacing", OptionInstance.noTooltip(), Options::percentValueLabel, OptionInstance.UnitDouble.INSTANCE, 0.0, $$0x -> {
      }
   );
   private static final Component MENU_BACKGROUND_BLURRINESS_TOOLTIP = Component.translatable("options.accessibility.menu_background_blurriness.tooltip");
   private static final int BLURRINESS_DEFAULT_VALUE = 5;
   private final OptionInstance<Integer> menuBackgroundBlurriness = new OptionInstance(
      "options.accessibility.menu_background_blurriness",
      OptionInstance.cachedConstantTooltip(MENU_BACKGROUND_BLURRINESS_TOOLTIP),
      Options::genericValueOrOffLabel,
      new OptionInstance.IntRange(0, 10),
      5,
      $$0x -> {
      }
   );
   private final OptionInstance<Double> textBackgroundOpacity = new OptionInstance(
      "options.accessibility.text_background_opacity",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> panoramaSpeed = new OptionInstance(
      "options.accessibility.panorama_speed", OptionInstance.noTooltip(), Options::percentValueLabel, OptionInstance.UnitDouble.INSTANCE, 1.0, $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_CONTRAST_MODE = Component.translatable("options.accessibility.high_contrast.tooltip");
   private final OptionInstance<Boolean> highContrast = OptionInstance.createBoolean(
      "options.accessibility.high_contrast", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_CONTRAST_MODE), false, $$0x -> {
         PackRepository $$1xx = Minecraft.getInstance().getResourcePackRepository();
         boolean $$2xx = $$1xx.getSelectedIds().contains("high_contrast");
         if (!$$2xx && $$0x) {
            if ($$1xx.addPack("high_contrast")) {
               this.updateResourcePacks($$1xx);
            }
         } else if ($$2xx && !$$0x && $$1xx.removePack("high_contrast")) {
            this.updateResourcePacks($$1xx);
         }
      }
   );
   private static final Component HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP = Component.translatable("options.accessibility.high_contrast_block_outline.tooltip");
   private final OptionInstance<Boolean> highContrastBlockOutline = OptionInstance.createBoolean(
      "options.accessibility.high_contrast_block_outline", OptionInstance.cachedConstantTooltip(HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP), false
   );
   private final OptionInstance<Boolean> narratorHotkey = OptionInstance.createBoolean(
      "options.accessibility.narrator_hotkey",
      OptionInstance.cachedConstantTooltip(
         InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY
            ? Component.translatable("options.accessibility.narrator_hotkey.mac.tooltip")
            : Component.translatable("options.accessibility.narrator_hotkey.tooltip")
      ),
      true
   );
   @Nullable
   public String fullscreenVideoModeString;
   public boolean hideServerAddress;
   public boolean advancedItemTooltips;
   public boolean pauseOnLostFocus = true;
   private final Set<PlayerModelPart> modelParts = EnumSet.allOf(PlayerModelPart.class);
   private final OptionInstance<HumanoidArm> mainHand = new OptionInstance<>(
      "options.mainHand",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(HumanoidArm.values()), HumanoidArm.CODEC),
      HumanoidArm.RIGHT,
      $$0x -> {
      }
   );
   public int overrideWidth;
   public int overrideHeight;
   private final OptionInstance<Double> chatScale = new OptionInstance(
      "options.chat.scale",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> (Component)($$1x == 0.0 ? CommonComponents.optionStatus($$0x, false) : percentValueLabel($$0x, $$1x)),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatWidth = new OptionInstance(
      "options.chat.width",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> pixelValueLabel($$0x, ChatComponent.getWidth($$1x)),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatHeightUnfocused = new OptionInstance(
      "options.chat.height.unfocused",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> pixelValueLabel($$0x, ChatComponent.getHeight($$1x)),
      OptionInstance.UnitDouble.INSTANCE,
      ChatComponent.defaultUnfocusedPct(),
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatHeightFocused = new OptionInstance(
      "options.chat.height.focused",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> pixelValueLabel($$0x, ChatComponent.getHeight($$1x)),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatDelay = new OptionInstance(
      "options.chat.delay_instant",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> $$1x <= 0.0
            ? Component.translatable("options.chat.delay_none")
            : Component.translatable("options.chat.delay", String.format(Locale.ROOT, "%.1f", $$1x)),
      new OptionInstance.IntRange(0, 60).xmap($$0x -> (double)$$0x / 10.0, $$0x -> (int)($$0x * 10.0)),
      Codec.doubleRange(0.0, 6.0),
      0.0,
      $$0x -> Minecraft.getInstance().getChatListener().setMessageDelay($$0x)
   );
   private static final Component ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME = Component.translatable("options.notifications.display_time.tooltip");
   private final OptionInstance<Double> notificationDisplayTime = new OptionInstance(
      "options.notifications.display_time",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME),
      ($$0x, $$1x) -> genericValueLabel($$0x, Component.translatable("options.multiplier", $$1x)),
      new OptionInstance.IntRange(5, 100).xmap($$0x -> (double)$$0x / 10.0, $$0x -> (int)($$0x * 10.0)),
      Codec.doubleRange(0.5, 10.0),
      1.0,
      $$0x -> {
      }
   );
   private final OptionInstance<Integer> mipmapLevels = new OptionInstance(
      "options.mipmapLevels",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> (Component)($$1x == 0 ? CommonComponents.optionStatus($$0x, false) : genericValueLabel($$0x, $$1x)),
      new OptionInstance.IntRange(0, 4),
      4,
      $$0x -> {
      }
   );
   public boolean useNativeTransport = true;
   private final OptionInstance<AttackIndicatorStatus> attackIndicator = new OptionInstance<>(
      "options.attackIndicator",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(AttackIndicatorStatus.values()), Codec.INT.xmap(AttackIndicatorStatus::byId, AttackIndicatorStatus::getId)),
      AttackIndicatorStatus.CROSSHAIR,
      $$0x -> {
      }
   );
   public TutorialSteps tutorialStep = TutorialSteps.MOVEMENT;
   public boolean joinedFirstServer = false;
   private final OptionInstance<Integer> biomeBlendRadius = new OptionInstance("options.biomeBlendRadius", OptionInstance.noTooltip(), ($$0x, $$1x) -> {
      int $$2xx = $$1x * 2 + 1;
      return genericValueLabel($$0x, Component.translatable("options.biomeBlendRadius." + $$2xx));
   }, new OptionInstance.IntRange(0, 7, false), 2, $$0x -> Minecraft.getInstance().levelRenderer.allChanged());
   private final OptionInstance<Double> mouseWheelSensitivity = new OptionInstance(
      "options.mouseWheelSensitivity",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> genericValueLabel($$0x, Component.literal(String.format(Locale.ROOT, "%.2f", $$1x))),
      new OptionInstance.IntRange(-200, 100).xmap(Options::logMouse, Options::unlogMouse),
      Codec.doubleRange(logMouse(-200), logMouse(100)),
      logMouse(0),
      $$0x -> {
      }
   );
   private final OptionInstance<Boolean> rawMouseInput = OptionInstance.createBoolean("options.rawMouseInput", true, $$0x -> {
      Window $$1xx = Minecraft.getInstance().getWindow();
      if ($$1xx != null) {
         $$1xx.updateRawMouseInput($$0x);
      }
   });
   private static final Component ALLOW_CURSOR_CHANGES_TOOLTIP = Component.translatable("options.allowCursorChanges.tooltip");
   private final OptionInstance<Boolean> allowCursorChanges = OptionInstance.createBoolean(
      "options.allowCursorChanges", OptionInstance.cachedConstantTooltip(ALLOW_CURSOR_CHANGES_TOOLTIP), true, $$0x -> {
         Window $$1xx = Minecraft.getInstance().getWindow();
         if ($$1xx != null) {
            $$1xx.setAllowCursorChanges($$0x);
         }
      }
   );
   public int glDebugVerbosity = 1;
   private final OptionInstance<Boolean> autoJump = OptionInstance.createBoolean("options.autoJump", false);
   private static final Component ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART = Component.translatable("options.rotateWithMinecart.tooltip");
   private final OptionInstance<Boolean> rotateWithMinecart = OptionInstance.createBoolean(
      "options.rotateWithMinecart", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART), false
   );
   private final OptionInstance<Boolean> operatorItemsTab = OptionInstance.createBoolean("options.operatorItemsTab", false);
   private final OptionInstance<Boolean> autoSuggestions = OptionInstance.createBoolean("options.autoSuggestCommands", true);
   private final OptionInstance<Boolean> chatColors = OptionInstance.createBoolean("options.chat.color", true);
   private final OptionInstance<Boolean> chatLinks = OptionInstance.createBoolean("options.chat.links", true);
   private final OptionInstance<Boolean> chatLinksPrompt = OptionInstance.createBoolean("options.chat.links.prompt", true);
   private final OptionInstance<Boolean> enableVsync = OptionInstance.createBoolean("options.vsync", true, $$0x -> {
      if (Minecraft.getInstance().getWindow() != null) {
         Minecraft.getInstance().getWindow().updateVsync($$0x);
      }
   });
   private final OptionInstance<Boolean> entityShadows = OptionInstance.createBoolean("options.entityShadows", true);
   private final OptionInstance<Boolean> forceUnicodeFont = OptionInstance.createBoolean("options.forceUnicodeFont", false, $$0x -> updateFontOptions());
   private final OptionInstance<Boolean> japaneseGlyphVariants = OptionInstance.createBoolean(
      "options.japaneseGlyphVariants",
      OptionInstance.cachedConstantTooltip(Component.translatable("options.japaneseGlyphVariants.tooltip")),
      japaneseGlyphVariantsDefault(),
      $$0x -> updateFontOptions()
   );
   private final OptionInstance<Boolean> invertXMouse = OptionInstance.createBoolean("options.invertMouseX", false);
   private final OptionInstance<Boolean> invertYMouse = OptionInstance.createBoolean("options.invertMouseY", false);
   private final OptionInstance<Boolean> discreteMouseScroll = OptionInstance.createBoolean("options.discrete_mouse_scroll", false);
   private static final Component REALMS_NOTIFICATIONS_TOOLTIP = Component.translatable("options.realmsNotifications.tooltip");
   private final OptionInstance<Boolean> realmsNotifications = OptionInstance.createBoolean(
      "options.realmsNotifications", OptionInstance.cachedConstantTooltip(REALMS_NOTIFICATIONS_TOOLTIP), true
   );
   private static final Component ALLOW_SERVER_LISTING_TOOLTIP = Component.translatable("options.allowServerListing.tooltip");
   private final OptionInstance<Boolean> allowServerListing = OptionInstance.createBoolean(
      "options.allowServerListing", OptionInstance.cachedConstantTooltip(ALLOW_SERVER_LISTING_TOOLTIP), true, $$0x -> {
      }
   );
   private final OptionInstance<Boolean> reducedDebugInfo = OptionInstance.createBoolean(
      "options.reducedDebugInfo", OptionInstance.noTooltip(), false, $$0x -> Minecraft.getInstance().debugEntries.rebuildCurrentList()
   );
   private final Map<SoundSource, OptionInstance<Double>> soundSourceVolumes = Util.makeEnumMap(
      SoundSource.class, $$0x -> this.createSoundSliderOptionInstance("soundCategory." + $$0x.getName(), $$0x)
   );
   private static final Component CLOSED_CAPTIONS_TOOLTIP = Component.translatable("options.showSubtitles.tooltip");
   private final OptionInstance<Boolean> showSubtitles = OptionInstance.createBoolean(
      "options.showSubtitles", OptionInstance.cachedConstantTooltip(CLOSED_CAPTIONS_TOOLTIP), false
   );
   private static final Component DIRECTIONAL_AUDIO_TOOLTIP_ON = Component.translatable("options.directionalAudio.on.tooltip");
   private static final Component DIRECTIONAL_AUDIO_TOOLTIP_OFF = Component.translatable("options.directionalAudio.off.tooltip");
   private final OptionInstance<Boolean> directionalAudio = OptionInstance.createBoolean(
      "options.directionalAudio",
      $$0x -> $$0x ? Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_ON) : Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_OFF),
      false,
      $$0x -> {
         SoundManager $$1xx = Minecraft.getInstance().getSoundManager();
         $$1xx.reload();
         $$1xx.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   );
   private final OptionInstance<Boolean> backgroundForChatOnly = new OptionInstance(
      "options.accessibility.text_background",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> $$1x
            ? Component.translatable("options.accessibility.text_background.chat")
            : Component.translatable("options.accessibility.text_background.everywhere"),
      OptionInstance.BOOLEAN_VALUES,
      true,
      $$0x -> {
      }
   );
   private final OptionInstance<Boolean> touchscreen = OptionInstance.createBoolean("options.touchscreen", false);
   private final OptionInstance<Boolean> fullscreen = OptionInstance.createBoolean("options.fullscreen", false, $$0x -> {
      Minecraft $$1xx = Minecraft.getInstance();
      if ($$1xx.getWindow() != null && $$1xx.getWindow().isFullscreen() != $$0x) {
         $$1xx.getWindow().toggleFullScreen();
         this.fullscreen().set($$1xx.getWindow().isFullscreen());
      }
   });
   private final OptionInstance<Boolean> bobView = OptionInstance.createBoolean("options.viewBobbing", true);
   private static final Component KEY_TOGGLE = Component.translatable("options.key.toggle");
   private static final Component KEY_HOLD = Component.translatable("options.key.hold");
   private final OptionInstance<Boolean> toggleCrouch = new OptionInstance(
      "key.sneak", OptionInstance.noTooltip(), ($$0x, $$1x) -> $$1x ? KEY_TOGGLE : KEY_HOLD, OptionInstance.BOOLEAN_VALUES, false, $$0x -> {
      }
   );
   private final OptionInstance<Boolean> toggleSprint = new OptionInstance(
      "key.sprint", OptionInstance.noTooltip(), ($$0x, $$1x) -> $$1x ? KEY_TOGGLE : KEY_HOLD, OptionInstance.BOOLEAN_VALUES, false, $$0x -> {
      }
   );
   private final OptionInstance<Boolean> toggleAttack = new OptionInstance(
      "key.attack", OptionInstance.noTooltip(), ($$0x, $$1x) -> $$1x ? KEY_TOGGLE : KEY_HOLD, OptionInstance.BOOLEAN_VALUES, false, $$0x -> {
      }
   );
   private final OptionInstance<Boolean> toggleUse = new OptionInstance(
      "key.use", OptionInstance.noTooltip(), ($$0x, $$1x) -> $$1x ? KEY_TOGGLE : KEY_HOLD, OptionInstance.BOOLEAN_VALUES, false, $$0x -> {
      }
   );
   private static final Component SPRINT_WINDOW_TOOLTIP = Component.translatable("options.sprintWindow.tooltip");
   private final OptionInstance<Integer> sprintWindow = new OptionInstance(
      "options.sprintWindow",
      OptionInstance.cachedConstantTooltip(SPRINT_WINDOW_TOOLTIP),
      ($$0x, $$1x) -> $$1x == 0
            ? genericValueLabel($$0x, Component.translatable("options.off"))
            : genericValueLabel($$0x, Component.translatable("options.value", $$1x)),
      new OptionInstance.IntRange(0, 10),
      7,
      $$0x -> {
      }
   );
   public boolean skipMultiplayerWarning;
   private static final Component CHAT_TOOLTIP_HIDE_MATCHED_NAMES = Component.translatable("options.hideMatchedNames.tooltip");
   private final OptionInstance<Boolean> hideMatchedNames = OptionInstance.createBoolean(
      "options.hideMatchedNames", OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_HIDE_MATCHED_NAMES), true
   );
   private final OptionInstance<Boolean> showAutosaveIndicator = OptionInstance.createBoolean("options.autosaveIndicator", true);
   private static final Component CHAT_TOOLTIP_ONLY_SHOW_SECURE = Component.translatable("options.onlyShowSecureChat.tooltip");
   private final OptionInstance<Boolean> onlyShowSecureChat = OptionInstance.createBoolean(
      "options.onlyShowSecureChat", OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_ONLY_SHOW_SECURE), false
   );
   private static final Component CHAT_TOOLTIP_SAVE_DRAFTS = Component.translatable("options.chat.drafts.tooltip");
   private final OptionInstance<Boolean> saveChatDrafts = OptionInstance.createBoolean(
      "options.chat.drafts", OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_SAVE_DRAFTS), false
   );
   public final KeyMapping keyUp = new KeyMapping("key.forward", 87, KeyMapping.Category.MOVEMENT);
   public final KeyMapping keyLeft = new KeyMapping("key.left", 65, KeyMapping.Category.MOVEMENT);
   public final KeyMapping keyDown = new KeyMapping("key.back", 83, KeyMapping.Category.MOVEMENT);
   public final KeyMapping keyRight = new KeyMapping("key.right", 68, KeyMapping.Category.MOVEMENT);
   public final KeyMapping keyJump = new KeyMapping("key.jump", 32, KeyMapping.Category.MOVEMENT);
   public final KeyMapping keyShift = new ToggleKeyMapping("key.sneak", 340, KeyMapping.Category.MOVEMENT, this.toggleCrouch::get, true);
   public final KeyMapping keySprint = new ToggleKeyMapping("key.sprint", 341, KeyMapping.Category.MOVEMENT, this.toggleSprint::get, true);
   public final KeyMapping keyInventory = new KeyMapping("key.inventory", 69, KeyMapping.Category.INVENTORY);
   public final KeyMapping keySwapOffhand = new KeyMapping("key.swapOffhand", 70, KeyMapping.Category.INVENTORY);
   public final KeyMapping keyDrop = new KeyMapping("key.drop", 81, KeyMapping.Category.INVENTORY);
   public final KeyMapping keyUse = new ToggleKeyMapping("key.use", InputConstants.Type.MOUSE, 1, KeyMapping.Category.GAMEPLAY, this.toggleUse::get, false);
   public final KeyMapping keyAttack = new ToggleKeyMapping(
      "key.attack", InputConstants.Type.MOUSE, 0, KeyMapping.Category.GAMEPLAY, this.toggleAttack::get, true
   );
   public final KeyMapping keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, KeyMapping.Category.GAMEPLAY);
   public final KeyMapping keyChat = new KeyMapping("key.chat", 84, KeyMapping.Category.MULTIPLAYER);
   public final KeyMapping keyPlayerList = new KeyMapping("key.playerlist", 258, KeyMapping.Category.MULTIPLAYER);
   public final KeyMapping keyCommand = new KeyMapping("key.command", 47, KeyMapping.Category.MULTIPLAYER);
   public final KeyMapping keySocialInteractions = new KeyMapping("key.socialInteractions", 80, KeyMapping.Category.MULTIPLAYER);
   public final KeyMapping keyScreenshot = new KeyMapping("key.screenshot", 291, KeyMapping.Category.MISC);
   public final KeyMapping keyTogglePerspective = new KeyMapping("key.togglePerspective", 294, KeyMapping.Category.MISC);
   public final KeyMapping keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
   public final KeyMapping keyFullscreen = new KeyMapping("key.fullscreen", 300, KeyMapping.Category.MISC);
   public final KeyMapping keyAdvancements = new KeyMapping("key.advancements", 76, KeyMapping.Category.MISC);
   public final KeyMapping keyQuickActions = new KeyMapping("key.quickActions", 71, KeyMapping.Category.MISC);
   public final KeyMapping[] keyHotbarSlots = new KeyMapping[]{
      new KeyMapping("key.hotbar.1", 49, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.2", 50, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.3", 51, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.4", 52, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.5", 53, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.6", 54, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.7", 55, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.8", 56, KeyMapping.Category.INVENTORY),
      new KeyMapping("key.hotbar.9", 57, KeyMapping.Category.INVENTORY)
   };
   public final KeyMapping keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", 67, KeyMapping.Category.CREATIVE);
   public final KeyMapping keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", 88, KeyMapping.Category.CREATIVE);
   public final KeyMapping keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.SPECTATOR);
   public final KeyMapping keySpectatorHotbar = new KeyMapping("key.spectatorHotbar", InputConstants.Type.MOUSE, 2, KeyMapping.Category.SPECTATOR);
   public final KeyMapping[] keyMappings = ArrayUtils.addAll(
      (KeyMapping[])(new KeyMapping[]{
         this.keyAttack,
         this.keyUse,
         this.keyUp,
         this.keyLeft,
         this.keyDown,
         this.keyRight,
         this.keyJump,
         this.keyShift,
         this.keySprint,
         this.keyDrop,
         this.keyInventory,
         this.keyChat,
         this.keyPlayerList,
         this.keyPickItem,
         this.keyCommand,
         this.keySocialInteractions,
         this.keyScreenshot,
         this.keyTogglePerspective,
         this.keySmoothCamera,
         this.keyFullscreen,
         this.keySpectatorOutlines,
         this.keySpectatorHotbar,
         this.keySwapOffhand,
         this.keySaveHotbarActivator,
         this.keyLoadHotbarActivator,
         this.keyAdvancements,
         this.keyQuickActions
      }),
      (KeyMapping[])this.keyHotbarSlots
   );
   protected Minecraft minecraft;
   private final File optionsFile;
   public boolean hideGui;
   private CameraType cameraType = CameraType.FIRST_PERSON;
   public String lastMpIp = "";
   public boolean smoothCamera;
   private final OptionInstance<Integer> fov = new OptionInstance(
      "options.fov",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> {
         return switch($$1x) {
            case 70 -> genericValueLabel($$0x, Component.translatable("options.fov.min"));
            case 110 -> genericValueLabel($$0x, Component.translatable("options.fov.max"));
            default -> genericValueLabel($$0x, $$1x);
         };
      },
      new OptionInstance.IntRange(30, 110),
      Codec.DOUBLE.xmap($$0x -> (int)($$0x * 40.0 + 70.0), $$0x -> ((double)$$0x.intValue() - 70.0) / 40.0),
      70,
      $$0x -> Minecraft.getInstance().levelRenderer.needsUpdate()
   );
   private static final Component TELEMETRY_TOOLTIP = Component.translatable(
      "options.telemetry.button.tooltip", Component.translatable("options.telemetry.state.minimal"), Component.translatable("options.telemetry.state.all")
   );
   private final OptionInstance<Boolean> telemetryOptInExtra = OptionInstance.createBoolean(
      "options.telemetry.button",
      OptionInstance.cachedConstantTooltip(TELEMETRY_TOOLTIP),
      ($$0x, $$1x) -> {
         Minecraft $$2xx = Minecraft.getInstance();
         if (!$$2xx.allowsTelemetry()) {
            return Component.translatable("options.telemetry.state.none");
         } else {
            return $$1x && $$2xx.extraTelemetryAvailable()
               ? Component.translatable("options.telemetry.state.all")
               : Component.translatable("options.telemetry.state.minimal");
         }
      },
      false,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT = Component.translatable("options.screenEffectScale.tooltip");
   private final OptionInstance<Double> screenEffectScale = new OptionInstance(
      "options.screenEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_FOV_EFFECT = Component.translatable("options.fovEffectScale.tooltip");
   private final OptionInstance<Double> fovEffectScale = new OptionInstance(
      "options.fovEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_FOV_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt),
      Codec.doubleRange(0.0, 1.0),
      1.0,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT = Component.translatable("options.darknessEffectScale.tooltip");
   private final OptionInstance<Double> darknessEffectScale = new OptionInstance(
      "options.darknessEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt),
      1.0,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_GLINT_SPEED = Component.translatable("options.glintSpeed.tooltip");
   private final OptionInstance<Double> glintSpeed = new OptionInstance(
      "options.glintSpeed",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_SPEED),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH = Component.translatable("options.glintStrength.tooltip");
   private final OptionInstance<Double> glintStrength = new OptionInstance(
      "options.glintStrength",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.75,
      $$0x -> {
      }
   );
   private static final Component ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH = Component.translatable("options.damageTiltStrength.tooltip");
   private final OptionInstance<Double> damageTiltStrength = new OptionInstance(
      "options.damageTiltStrength",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      $$0x -> {
      }
   );
   private final OptionInstance<Double> gamma = new OptionInstance("options.gamma", OptionInstance.noTooltip(), ($$0x, $$1x) -> {
      int $$2xx = (int)($$1x * 100.0);
      if ($$2xx == 0) {
         return genericValueLabel($$0x, Component.translatable("options.gamma.min"));
      } else if ($$2xx == 50) {
         return genericValueLabel($$0x, Component.translatable("options.gamma.default"));
      } else {
         return $$2xx == 100 ? genericValueLabel($$0x, Component.translatable("options.gamma.max")) : genericValueLabel($$0x, $$2xx);
      }
   }, OptionInstance.UnitDouble.INSTANCE, 0.5, $$0x -> {
   });
   public static final int AUTO_GUI_SCALE = 0;
   private static final int MAX_GUI_SCALE_INCLUSIVE = 2147483646;
   private final OptionInstance<Integer> guiScale = new OptionInstance(
      "options.guiScale",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> $$1x == 0 ? Component.translatable("options.guiScale.auto") : Component.literal(Integer.toString($$1x)),
      new OptionInstance.ClampingLazyMaxIntRange(0, () -> {
         Minecraft $$0xx = Minecraft.getInstance();
         return !$$0xx.isRunning() ? 2147483646 : $$0xx.getWindow().calculateScale(0, $$0xx.isEnforceUnicode());
      }, 2147483646),
      0,
      $$0x -> this.minecraft.resizeDisplay()
   );
   private final OptionInstance<ParticleStatus> particles = new OptionInstance<>(
      "options.particles",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(ParticleStatus.values()), Codec.INT.xmap(ParticleStatus::byId, ParticleStatus::getId)),
      ParticleStatus.ALL,
      $$0x -> {
      }
   );
   private final OptionInstance<NarratorStatus> narrator = new OptionInstance(
      "options.narrator",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> (Component)(this.minecraft.getNarrator().isActive() ? $$1x.getName() : Component.translatable("options.narrator.notavailable")),
      new OptionInstance.Enum(Arrays.asList(NarratorStatus.values()), Codec.INT.xmap(NarratorStatus::byId, NarratorStatus::getId)),
      NarratorStatus.OFF,
      $$0x -> this.minecraft.getNarrator().updateNarratorStatus($$0x)
   );
   public String languageCode = "en_us";
   private final OptionInstance<String> soundDevice = new OptionInstance(
      "options.audioDevice",
      OptionInstance.noTooltip(),
      ($$0x, $$1x) -> {
         if ("".equals($$1x)) {
            return Component.translatable("options.audioDevice.default");
         } else {
            return $$1x.startsWith("OpenAL Soft on ") ? Component.literal($$1x.substring(SoundEngine.OPEN_AL_SOFT_PREFIX_LENGTH)) : Component.literal($$1x);
         }
      },
      new OptionInstance.LazyEnum(
         () -> Stream.concat(Stream.of(""), Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().stream()).toList(),
         $$0x -> Minecraft.getInstance().isRunning() && $$0x != "" && !Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().contains($$0x)
               ? Optional.empty()
               : Optional.of($$0x),
         Codec.STRING
      ),
      "",
      $$0x -> {
         SoundManager $$1xx = Minecraft.getInstance().getSoundManager();
         $$1xx.reload();
         $$1xx.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   );
   public boolean onboardAccessibility = true;
   private static final Component MUSIC_FREQUENCY_TOOLTIP = Component.translatable("options.music_frequency.tooltip");
   private final OptionInstance<MusicManager.MusicFrequency> musicFrequency = new OptionInstance<>(
      "options.music_frequency",
      OptionInstance.cachedConstantTooltip(MUSIC_FREQUENCY_TOOLTIP),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(MusicManager.MusicFrequency.values()), MusicManager.MusicFrequency.CODEC),
      MusicManager.MusicFrequency.DEFAULT,
      $$0x -> Minecraft.getInstance().getMusicManager().setMinutesBetweenSongs($$0x)
   );
   private static final Component NOW_PLAYING_TOAST_TOOLTIP = Component.translatable("options.showNowPlayingToast.tooltip");
   private final OptionInstance<Boolean> showNowPlayingToast = OptionInstance.createBoolean(
      "options.showNowPlayingToast", OptionInstance.cachedConstantTooltip(NOW_PLAYING_TOAST_TOOLTIP), false, $$0x -> {
         if ($$0x) {
            this.minecraft.getToastManager().createNowPlayingToast();
         } else {
            this.minecraft.getToastManager().removeNowPlayingToast();
         }
      }
   );
   public boolean syncWrites;
   public boolean startedCleanly = true;

   public OptionInstance<Boolean> darkMojangStudiosBackground() {
      return this.darkMojangStudiosBackground;
   }

   public OptionInstance<Boolean> hideLightningFlash() {
      return this.hideLightningFlash;
   }

   public OptionInstance<Boolean> hideSplashTexts() {
      return this.hideSplashTexts;
   }

   public OptionInstance<Double> sensitivity() {
      return this.sensitivity;
   }

   public OptionInstance<Integer> renderDistance() {
      return this.renderDistance;
   }

   public OptionInstance<Integer> simulationDistance() {
      return this.simulationDistance;
   }

   public OptionInstance<Double> entityDistanceScaling() {
      return this.entityDistanceScaling;
   }

   public OptionInstance<Integer> framerateLimit() {
      return this.framerateLimit;
   }

   public OptionInstance<InactivityFpsLimit> inactivityFpsLimit() {
      return this.inactivityFpsLimit;
   }

   public OptionInstance<CloudStatus> cloudStatus() {
      return this.cloudStatus;
   }

   public OptionInstance<Integer> cloudRange() {
      return this.cloudRange;
   }

   public OptionInstance<GraphicsStatus> graphicsMode() {
      return this.graphicsMode;
   }

   public OptionInstance<Boolean> ambientOcclusion() {
      return this.ambientOcclusion;
   }

   public OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates() {
      return this.prioritizeChunkUpdates;
   }

   public void updateResourcePacks(PackRepository $$0) {
      List<String> $$1 = ImmutableList.copyOf(this.resourcePacks);
      this.resourcePacks.clear();
      this.incompatibleResourcePacks.clear();

      for(Pack $$2 : $$0.getSelectedPacks()) {
         if (!$$2.isFixedPosition()) {
            this.resourcePacks.add($$2.getId());
            if (!$$2.getCompatibility().isCompatible()) {
               this.incompatibleResourcePacks.add($$2.getId());
            }
         }
      }

      this.save();
      List<String> $$3 = ImmutableList.copyOf(this.resourcePacks);
      if (!$$3.equals($$1)) {
         this.minecraft.reloadResourcePacks();
      }
   }

   public OptionInstance<ChatVisiblity> chatVisibility() {
      return this.chatVisibility;
   }

   public OptionInstance<Double> chatOpacity() {
      return this.chatOpacity;
   }

   public OptionInstance<Double> chatLineSpacing() {
      return this.chatLineSpacing;
   }

   public OptionInstance<Integer> menuBackgroundBlurriness() {
      return this.menuBackgroundBlurriness;
   }

   public int getMenuBackgroundBlurriness() {
      return this.menuBackgroundBlurriness().get();
   }

   public OptionInstance<Double> textBackgroundOpacity() {
      return this.textBackgroundOpacity;
   }

   public OptionInstance<Double> panoramaSpeed() {
      return this.panoramaSpeed;
   }

   public OptionInstance<Boolean> highContrast() {
      return this.highContrast;
   }

   public OptionInstance<Boolean> highContrastBlockOutline() {
      return this.highContrastBlockOutline;
   }

   public OptionInstance<Boolean> narratorHotkey() {
      return this.narratorHotkey;
   }

   public OptionInstance<HumanoidArm> mainHand() {
      return this.mainHand;
   }

   public OptionInstance<Double> chatScale() {
      return this.chatScale;
   }

   public OptionInstance<Double> chatWidth() {
      return this.chatWidth;
   }

   public OptionInstance<Double> chatHeightUnfocused() {
      return this.chatHeightUnfocused;
   }

   public OptionInstance<Double> chatHeightFocused() {
      return this.chatHeightFocused;
   }

   public OptionInstance<Double> chatDelay() {
      return this.chatDelay;
   }

   public OptionInstance<Double> notificationDisplayTime() {
      return this.notificationDisplayTime;
   }

   public OptionInstance<Integer> mipmapLevels() {
      return this.mipmapLevels;
   }

   public OptionInstance<AttackIndicatorStatus> attackIndicator() {
      return this.attackIndicator;
   }

   public OptionInstance<Integer> biomeBlendRadius() {
      return this.biomeBlendRadius;
   }

   private static double logMouse(int $$0) {
      return Math.pow(10.0, (double)$$0 / 100.0);
   }

   private static int unlogMouse(double $$0) {
      return Mth.floor(Math.log10($$0) * 100.0);
   }

   public OptionInstance<Double> mouseWheelSensitivity() {
      return this.mouseWheelSensitivity;
   }

   public OptionInstance<Boolean> rawMouseInput() {
      return this.rawMouseInput;
   }

   public OptionInstance<Boolean> allowCursorChanges() {
      return this.allowCursorChanges;
   }

   public OptionInstance<Boolean> autoJump() {
      return this.autoJump;
   }

   public OptionInstance<Boolean> rotateWithMinecart() {
      return this.rotateWithMinecart;
   }

   public OptionInstance<Boolean> operatorItemsTab() {
      return this.operatorItemsTab;
   }

   public OptionInstance<Boolean> autoSuggestions() {
      return this.autoSuggestions;
   }

   public OptionInstance<Boolean> chatColors() {
      return this.chatColors;
   }

   public OptionInstance<Boolean> chatLinks() {
      return this.chatLinks;
   }

   public OptionInstance<Boolean> chatLinksPrompt() {
      return this.chatLinksPrompt;
   }

   public OptionInstance<Boolean> enableVsync() {
      return this.enableVsync;
   }

   public OptionInstance<Boolean> entityShadows() {
      return this.entityShadows;
   }

   private static void updateFontOptions() {
      Minecraft $$0 = Minecraft.getInstance();
      if ($$0.getWindow() != null) {
         $$0.updateFontOptions();
         $$0.resizeDisplay();
      }
   }

   public OptionInstance<Boolean> forceUnicodeFont() {
      return this.forceUnicodeFont;
   }

   private static boolean japaneseGlyphVariantsDefault() {
      return Locale.getDefault().getLanguage().equalsIgnoreCase("ja");
   }

   public OptionInstance<Boolean> japaneseGlyphVariants() {
      return this.japaneseGlyphVariants;
   }

   public OptionInstance<Boolean> invertMouseX() {
      return this.invertXMouse;
   }

   public OptionInstance<Boolean> invertMouseY() {
      return this.invertYMouse;
   }

   public OptionInstance<Boolean> discreteMouseScroll() {
      return this.discreteMouseScroll;
   }

   public OptionInstance<Boolean> realmsNotifications() {
      return this.realmsNotifications;
   }

   public OptionInstance<Boolean> allowServerListing() {
      return this.allowServerListing;
   }

   public OptionInstance<Boolean> reducedDebugInfo() {
      return this.reducedDebugInfo;
   }

   public final float getFinalSoundSourceVolume(SoundSource $$0) {
      return $$0 == SoundSource.MASTER ? this.getSoundSourceVolume($$0) : this.getSoundSourceVolume($$0) * this.getSoundSourceVolume(SoundSource.MASTER);
   }

   public final float getSoundSourceVolume(SoundSource $$0) {
      return ((Double)this.getSoundSourceOptionInstance($$0).get()).floatValue();
   }

   public final OptionInstance<Double> getSoundSourceOptionInstance(SoundSource $$0) {
      return (OptionInstance<Double>)Objects.requireNonNull((OptionInstance)this.soundSourceVolumes.get($$0));
   }

   private OptionInstance<Double> createSoundSliderOptionInstance(String $$0, SoundSource $$1) {
      return new OptionInstance($$0, OptionInstance.noTooltip(), Options::percentValueOrOffLabel, OptionInstance.UnitDouble.INSTANCE, 1.0, $$1x -> {
         Minecraft $$2 = Minecraft.getInstance();
         SoundManager $$3 = $$2.getSoundManager();
         $$3.updateSourceVolume($$1);
         if ($$2.level == null) {
            SoundPreviewHandler.preview($$3, $$1, $$1x.floatValue());
         }
      });
   }

   public OptionInstance<Boolean> showSubtitles() {
      return this.showSubtitles;
   }

   public OptionInstance<Boolean> directionalAudio() {
      return this.directionalAudio;
   }

   public OptionInstance<Boolean> backgroundForChatOnly() {
      return this.backgroundForChatOnly;
   }

   public OptionInstance<Boolean> touchscreen() {
      return this.touchscreen;
   }

   public OptionInstance<Boolean> fullscreen() {
      return this.fullscreen;
   }

   public OptionInstance<Boolean> bobView() {
      return this.bobView;
   }

   public OptionInstance<Boolean> toggleCrouch() {
      return this.toggleCrouch;
   }

   public OptionInstance<Boolean> toggleSprint() {
      return this.toggleSprint;
   }

   public OptionInstance<Boolean> toggleAttack() {
      return this.toggleAttack;
   }

   public OptionInstance<Boolean> toggleUse() {
      return this.toggleUse;
   }

   public OptionInstance<Integer> sprintWindow() {
      return this.sprintWindow;
   }

   public OptionInstance<Boolean> hideMatchedNames() {
      return this.hideMatchedNames;
   }

   public OptionInstance<Boolean> showAutosaveIndicator() {
      return this.showAutosaveIndicator;
   }

   public OptionInstance<Boolean> onlyShowSecureChat() {
      return this.onlyShowSecureChat;
   }

   public OptionInstance<Boolean> saveChatDrafts() {
      return this.saveChatDrafts;
   }

   public OptionInstance<Integer> fov() {
      return this.fov;
   }

   public OptionInstance<Boolean> telemetryOptInExtra() {
      return this.telemetryOptInExtra;
   }

   public OptionInstance<Double> screenEffectScale() {
      return this.screenEffectScale;
   }

   public OptionInstance<Double> fovEffectScale() {
      return this.fovEffectScale;
   }

   public OptionInstance<Double> darknessEffectScale() {
      return this.darknessEffectScale;
   }

   public OptionInstance<Double> glintSpeed() {
      return this.glintSpeed;
   }

   public OptionInstance<Double> glintStrength() {
      return this.glintStrength;
   }

   public OptionInstance<Double> damageTiltStrength() {
      return this.damageTiltStrength;
   }

   public OptionInstance<Double> gamma() {
      return this.gamma;
   }

   public OptionInstance<Integer> guiScale() {
      return this.guiScale;
   }

   public OptionInstance<ParticleStatus> particles() {
      return this.particles;
   }

   public OptionInstance<NarratorStatus> narrator() {
      return this.narrator;
   }

   public OptionInstance<String> soundDevice() {
      return this.soundDevice;
   }

   public void onboardingAccessibilityFinished() {
      this.onboardAccessibility = false;
      this.save();
   }

   public OptionInstance<MusicManager.MusicFrequency> musicFrequency() {
      return this.musicFrequency;
   }

   public OptionInstance<Boolean> showNowPlayingToast() {
      return this.showNowPlayingToast;
   }

   public Options(Minecraft $$0, File $$1) {
      this.minecraft = $$0;
      this.optionsFile = new File($$1, "options.txt");
      boolean $$2 = Runtime.getRuntime().maxMemory() >= 1000000000L;
      this.renderDistance = new OptionInstance(
         "options.renderDistance",
         OptionInstance.noTooltip(),
         ($$0x, $$1x) -> genericValueLabel($$0x, Component.translatable("options.chunks", $$1x)),
         new OptionInstance.IntRange(2, $$2 ? 32 : 16, false),
         12,
         $$0x -> Minecraft.getInstance().levelRenderer.needsUpdate()
      );
      this.simulationDistance = new OptionInstance(
         "options.simulationDistance",
         OptionInstance.noTooltip(),
         ($$0x, $$1x) -> genericValueLabel($$0x, Component.translatable("options.chunks", $$1x)),
         new OptionInstance.IntRange(SharedConstants.DEBUG_ALLOW_LOW_SIM_DISTANCE ? 2 : 5, $$2 ? 32 : 16, false),
         12,
         $$0x -> {
         }
      );
      this.syncWrites = Util.getPlatform() == Util.OS.WINDOWS;
      this.load();
   }

   public float getBackgroundOpacity(float $$0) {
      return this.backgroundForChatOnly.get() ? $$0 : ((Double)this.textBackgroundOpacity().get()).floatValue();
   }

   public int getBackgroundColor(float $$0) {
      return ARGB.colorFromFloat(this.getBackgroundOpacity($$0), 0.0F, 0.0F, 0.0F);
   }

   public int getBackgroundColor(int $$0) {
      return this.backgroundForChatOnly.get() ? $$0 : ARGB.colorFromFloat(((Double)this.textBackgroundOpacity.get()).floatValue(), 0.0F, 0.0F, 0.0F);
   }

   private void processDumpedOptions(Options.OptionAccess $$0) {
      $$0.process("ao", this.ambientOcclusion);
      $$0.process("biomeBlendRadius", this.biomeBlendRadius);
      $$0.process("enableVsync", this.enableVsync);
      $$0.process("entityDistanceScaling", this.entityDistanceScaling);
      $$0.process("entityShadows", this.entityShadows);
      $$0.process("forceUnicodeFont", this.forceUnicodeFont);
      $$0.process("japaneseGlyphVariants", this.japaneseGlyphVariants);
      $$0.process("fov", this.fov);
      $$0.process("fovEffectScale", this.fovEffectScale);
      $$0.process("darknessEffectScale", this.darknessEffectScale);
      $$0.process("glintSpeed", this.glintSpeed);
      $$0.process("glintStrength", this.glintStrength);
      $$0.process("prioritizeChunkUpdates", this.prioritizeChunkUpdates);
      $$0.process("fullscreen", this.fullscreen);
      $$0.process("gamma", this.gamma);
      $$0.process("graphicsMode", this.graphicsMode);
      $$0.process("guiScale", this.guiScale);
      $$0.process("maxFps", this.framerateLimit);
      $$0.process("inactivityFpsLimit", this.inactivityFpsLimit);
      $$0.process("mipmapLevels", this.mipmapLevels);
      $$0.process("narrator", this.narrator);
      $$0.process("particles", this.particles);
      $$0.process("reducedDebugInfo", this.reducedDebugInfo);
      $$0.process("renderClouds", this.cloudStatus);
      $$0.process("cloudRange", this.cloudRange);
      $$0.process("renderDistance", this.renderDistance);
      $$0.process("simulationDistance", this.simulationDistance);
      $$0.process("screenEffectScale", this.screenEffectScale);
      $$0.process("soundDevice", this.soundDevice);
   }

   private void processOptions(Options.FieldAccess $$0) {
      this.processDumpedOptions($$0);
      $$0.process("autoJump", this.autoJump);
      $$0.process("rotateWithMinecart", this.rotateWithMinecart);
      $$0.process("operatorItemsTab", this.operatorItemsTab);
      $$0.process("autoSuggestions", this.autoSuggestions);
      $$0.process("chatColors", this.chatColors);
      $$0.process("chatLinks", this.chatLinks);
      $$0.process("chatLinksPrompt", this.chatLinksPrompt);
      $$0.process("discrete_mouse_scroll", this.discreteMouseScroll);
      $$0.process("invertXMouse", this.invertXMouse);
      $$0.process("invertYMouse", this.invertYMouse);
      $$0.process("realmsNotifications", this.realmsNotifications);
      $$0.process("showSubtitles", this.showSubtitles);
      $$0.process("directionalAudio", this.directionalAudio);
      $$0.process("touchscreen", this.touchscreen);
      $$0.process("bobView", this.bobView);
      $$0.process("toggleCrouch", this.toggleCrouch);
      $$0.process("toggleSprint", this.toggleSprint);
      $$0.process("toggleAttack", this.toggleAttack);
      $$0.process("toggleUse", this.toggleUse);
      $$0.process("sprintWindow", this.sprintWindow);
      $$0.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
      $$0.process("hideLightningFlashes", this.hideLightningFlash);
      $$0.process("hideSplashTexts", this.hideSplashTexts);
      $$0.process("mouseSensitivity", this.sensitivity);
      $$0.process("damageTiltStrength", this.damageTiltStrength);
      $$0.process("highContrast", this.highContrast);
      $$0.process("highContrastBlockOutline", this.highContrastBlockOutline);
      $$0.process("narratorHotkey", this.narratorHotkey);
      this.resourcePacks = $$0.process("resourcePacks", this.resourcePacks, Options::readListOfStrings, GSON::toJson);
      this.incompatibleResourcePacks = $$0.process("incompatibleResourcePacks", this.incompatibleResourcePacks, Options::readListOfStrings, GSON::toJson);
      this.lastMpIp = $$0.process("lastServer", this.lastMpIp);
      this.languageCode = $$0.process("lang", this.languageCode);
      $$0.process("chatVisibility", this.chatVisibility);
      $$0.process("chatOpacity", this.chatOpacity);
      $$0.process("chatLineSpacing", this.chatLineSpacing);
      $$0.process("textBackgroundOpacity", this.textBackgroundOpacity);
      $$0.process("backgroundForChatOnly", this.backgroundForChatOnly);
      this.hideServerAddress = $$0.process("hideServerAddress", this.hideServerAddress);
      this.advancedItemTooltips = $$0.process("advancedItemTooltips", this.advancedItemTooltips);
      this.pauseOnLostFocus = $$0.process("pauseOnLostFocus", this.pauseOnLostFocus);
      this.overrideWidth = $$0.process("overrideWidth", this.overrideWidth);
      this.overrideHeight = $$0.process("overrideHeight", this.overrideHeight);
      $$0.process("chatHeightFocused", this.chatHeightFocused);
      $$0.process("chatDelay", this.chatDelay);
      $$0.process("chatHeightUnfocused", this.chatHeightUnfocused);
      $$0.process("chatScale", this.chatScale);
      $$0.process("chatWidth", this.chatWidth);
      $$0.process("notificationDisplayTime", this.notificationDisplayTime);
      this.useNativeTransport = $$0.process("useNativeTransport", this.useNativeTransport);
      $$0.process("mainHand", this.mainHand);
      $$0.process("attackIndicator", this.attackIndicator);
      this.tutorialStep = $$0.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, TutorialSteps::getName);
      $$0.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
      $$0.process("rawMouseInput", this.rawMouseInput);
      $$0.process("allowCursorChanges", this.allowCursorChanges);
      this.glDebugVerbosity = $$0.process("glDebugVerbosity", this.glDebugVerbosity);
      this.skipMultiplayerWarning = $$0.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
      $$0.process("hideMatchedNames", this.hideMatchedNames);
      this.joinedFirstServer = $$0.process("joinedFirstServer", this.joinedFirstServer);
      this.syncWrites = $$0.process("syncChunkWrites", this.syncWrites);
      $$0.process("showAutosaveIndicator", this.showAutosaveIndicator);
      $$0.process("allowServerListing", this.allowServerListing);
      $$0.process("onlyShowSecureChat", this.onlyShowSecureChat);
      $$0.process("saveChatDrafts", this.saveChatDrafts);
      $$0.process("panoramaScrollSpeed", this.panoramaSpeed);
      $$0.process("telemetryOptInExtra", this.telemetryOptInExtra);
      this.onboardAccessibility = $$0.process("onboardAccessibility", this.onboardAccessibility);
      $$0.process("menuBackgroundBlurriness", this.menuBackgroundBlurriness);
      this.startedCleanly = $$0.process("startedCleanly", this.startedCleanly);
      $$0.process("showNowPlayingToast", this.showNowPlayingToast);
      $$0.process("musicFrequency", this.musicFrequency);

      for(KeyMapping $$1 : this.keyMappings) {
         String $$2 = $$1.saveString();
         String $$3 = $$0.process("key_" + $$1.getName(), $$2);
         if (!$$2.equals($$3)) {
            $$1.setKey(InputConstants.getKey($$3));
         }
      }

      for(SoundSource $$4 : SoundSource.values()) {
         $$0.process("soundCategory_" + $$4.getName(), (OptionInstance)this.soundSourceVolumes.get($$4));
      }

      for(PlayerModelPart $$5 : PlayerModelPart.values()) {
         boolean $$6 = this.modelParts.contains($$5);
         boolean $$7 = $$0.process("modelPart_" + $$5.getId(), $$6);
         if ($$7 != $$6) {
            this.setModelPart($$5, $$7);
         }
      }
   }

   public void load() {
      try {
         if (!this.optionsFile.exists()) {
            return;
         }

         CompoundTag $$0 = new CompoundTag();
         BufferedReader $$1 = Files.newReader(this.optionsFile, Charsets.UTF_8);

         try {
            $$1.lines().forEach($$1 -> {
               try {
                  Iterator<String> $$2xx = OPTION_SPLITTER.split($$1).iterator();
                  $$0.putString((String)$$2xx.next(), (String)$$2xx.next());
               } catch (Exception var3xx) {
                  LOGGER.warn("Skipping bad option: {}", $$1);
               }
            });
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

         final CompoundTag $$2 = this.dataFix($$0);
         Optional<String> $$3 = $$2.getString("fancyGraphics");
         if ($$3.isPresent() && !$$2.contains("graphicsMode")) {
            this.graphicsMode.set(isTrue((String)$$3.get()) ? GraphicsStatus.FANCY : GraphicsStatus.FAST);
         }

         this.processOptions(
            new Options.FieldAccess(this) {
               // $VF: Could not properly define all variable types!
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               @Nullable
               private String getValue(String $$0) {
                  Tag $$1 = $$2.get($$0);
                  if ($$1 == null) {
                     return null;
                  } else if ($$1 instanceof StringTag var3) {
                     <unknown> var10000 = var3;
   
                     try {
                        var7 = var10000.value();
                     } catch (Throwable var6) {
                        throw new MatchException(var6.toString(), var6);
                     }
   
                     return var7;
                  } else {
                     throw new IllegalStateException("Cannot read field of wrong type, expected string: " + $$1);
                  }
               }
   
               @Override
               public <T> void process(String $$0, OptionInstance<T> $$1) {
                  String $$2 = this.getValue($$0);
                  if ($$2 != null) {
                     JsonElement $$3 = LenientJsonParser.parse($$2.isEmpty() ? "\"\"" : $$2);
                     $$1.codec()
                        .parse(JsonOps.INSTANCE, $$3)
                        .ifError($$2xx -> Options.LOGGER.error("Error parsing option value {} for option {}: {}", $$2, $$1, $$2xx.message()))
                        .ifSuccess($$1::set);
                  }
               }
   
               @Override
               public int process(String $$0, int $$1) {
                  String $$2 = this.getValue($$0);
                  if ($$2 != null) {
                     try {
                        return Integer.parseInt($$2);
                     } catch (NumberFormatException var5) {
                        Options.LOGGER.warn("Invalid integer value for option {} = {}", $$0, $$2, var5);
                     }
                  }
   
                  return $$1;
               }
   
               @Override
               public boolean process(String $$0, boolean $$1) {
                  String $$2 = this.getValue($$0);
                  return $$2 != null ? Options.isTrue($$2) : $$1;
               }
   
               @Override
               public String process(String $$0, String $$1) {
                  return MoreObjects.firstNonNull(this.getValue($$0), $$1);
               }
   
               @Override
               public float process(String $$0, float $$1) {
                  String $$2 = this.getValue($$0);
                  if ($$2 == null) {
                     return $$1;
                  } else if (Options.isTrue($$2)) {
                     return 1.0F;
                  } else if (Options.isFalse($$2)) {
                     return 0.0F;
                  } else {
                     try {
                        return Float.parseFloat($$2);
                     } catch (NumberFormatException var5) {
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", $$0, $$2, var5);
                        return $$1;
                     }
                  }
               }
   
               @Override
               public <T> T process(String $$0, T $$1, Function<String, T> $$2, Function<T, String> $$3) {
                  String $$4 = this.getValue($$0);
                  return (T)($$4 == null ? $$1 : $$2.apply($$4));
               }
            }
         );
         $$2.getString("fullscreenResolution").ifPresent($$0 -> this.fullscreenVideoModeString = $$0);
         KeyMapping.resetMapping();
      } catch (Exception var7) {
         LOGGER.error("Failed to load options", var7);
      }
   }

   static boolean isTrue(String $$0) {
      return "true".equals($$0);
   }

   static boolean isFalse(String $$0) {
      return "false".equals($$0);
   }

   private CompoundTag dataFix(CompoundTag $$0) {
      int $$1 = 0;

      try {
         $$1 = $$0.getString("version").map(Integer::parseInt).orElse(0);
      } catch (RuntimeException var4) {
      }

      return DataFixTypes.OPTIONS.updateToCurrentVersion(this.minecraft.getFixerUpper(), $$0, $$1);
   }

   public void save() {
      try {
         final PrintWriter $$0 = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8));

         try {
            $$0.println("version:" + SharedConstants.getCurrentVersion().dataVersion().version());
            this.processOptions(
               new Options.FieldAccess(this) {
                  public void writePrefix(String $$0) {
                     $$0.print($$0);
                     $$0.print(':');
                  }
   
                  @Override
                  public <T> void process(String $$0, OptionInstance<T> $$1) {
                     $$1.codec()
                        .encodeStart(JsonOps.INSTANCE, $$1.get())
                        .ifError($$1x -> Options.LOGGER.error("Error saving option {}: {}", $$1, $$1x.message()))
                        .ifSuccess($$2x -> {
                           this.writePrefix($$0);
                           $$0.println(Options.GSON.toJson($$2x));
                        });
                  }
   
                  @Override
                  public int process(String $$0, int $$1) {
                     this.writePrefix($$0);
                     $$0.println($$1);
                     return $$1;
                  }
   
                  @Override
                  public boolean process(String $$0, boolean $$1) {
                     this.writePrefix($$0);
                     $$0.println($$1);
                     return $$1;
                  }
   
                  @Override
                  public String process(String $$0, String $$1) {
                     this.writePrefix($$0);
                     $$0.println($$1);
                     return $$1;
                  }
   
                  @Override
                  public float process(String $$0, float $$1) {
                     this.writePrefix($$0);
                     $$0.println($$1);
                     return $$1;
                  }
   
                  @Override
                  public <T> T process(String $$0, T $$1, Function<String, T> $$2x, Function<T, String> $$3) {
                     this.writePrefix($$0);
                     $$0.println((String)$$3.apply($$1));
                     return $$1;
                  }
               }
            );
            String $$1 = this.getFullscreenVideoModeString();
            if ($$1 != null) {
               $$0.println("fullscreenResolution:" + $$1);
            }
         } catch (Throwable var5) {
            try {
               $$0.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         $$0.close();
      } catch (Exception var6) {
         LOGGER.error("Failed to save options", var6);
      }

      this.broadcastOptions();
   }

   @Nullable
   private String getFullscreenVideoModeString() {
      Window $$0 = this.minecraft.getWindow();
      if ($$0 == null) {
         return this.fullscreenVideoModeString;
      } else {
         return $$0.getPreferredFullscreenVideoMode().isPresent() ? ((VideoMode)$$0.getPreferredFullscreenVideoMode().get()).write() : null;
      }
   }

   public ClientInformation buildPlayerInformation() {
      int $$0 = 0;

      for(PlayerModelPart $$1 : this.modelParts) {
         $$0 |= $$1.getMask();
      }

      return new ClientInformation(
         this.languageCode,
         this.renderDistance.get(),
         this.chatVisibility.get(),
         this.chatColors.get(),
         $$0,
         this.mainHand.get(),
         this.minecraft.isTextFilteringEnabled(),
         this.allowServerListing.get(),
         this.particles.get()
      );
   }

   public void broadcastOptions() {
      if (this.minecraft.player != null) {
         this.minecraft.player.connection.broadcastClientInformation(this.buildPlayerInformation());
      }
   }

   public void setModelPart(PlayerModelPart $$0, boolean $$1) {
      if ($$1) {
         this.modelParts.add($$0);
      } else {
         this.modelParts.remove($$0);
      }
   }

   public boolean isModelPartEnabled(PlayerModelPart $$0) {
      return this.modelParts.contains($$0);
   }

   public CloudStatus getCloudsType() {
      return this.cloudStatus.get();
   }

   public boolean useNativeTransport() {
      return this.useNativeTransport;
   }

   public void loadSelectedResourcePacks(PackRepository $$0) {
      Set<String> $$1 = Sets.newLinkedHashSet();
      Iterator<String> $$2 = this.resourcePacks.iterator();

      while($$2.hasNext()) {
         String $$3 = (String)$$2.next();
         Pack $$4 = $$0.getPack($$3);
         if ($$4 == null && !$$3.startsWith("file/")) {
            $$4 = $$0.getPack("file/" + $$3);
         }

         if ($$4 == null) {
            LOGGER.warn("Removed resource pack {} from options because it doesn't seem to exist anymore", $$3);
            $$2.remove();
         } else if (!$$4.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains($$3)) {
            LOGGER.warn("Removed resource pack {} from options because it is no longer compatible", $$3);
            $$2.remove();
         } else if ($$4.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains($$3)) {
            LOGGER.info("Removed resource pack {} from incompatibility list because it's now compatible", $$3);
            this.incompatibleResourcePacks.remove($$3);
         } else {
            $$1.add($$4.getId());
         }
      }

      $$0.setSelected($$1);
   }

   public CameraType getCameraType() {
      return this.cameraType;
   }

   public void setCameraType(CameraType $$0) {
      this.cameraType = $$0;
   }

   private static List<String> readListOfStrings(String $$0) {
      List<String> $$1 = GsonHelper.fromNullableJson(GSON, $$0, LIST_OF_STRINGS_TYPE);
      return (List<String>)($$1 != null ? $$1 : Lists.newArrayList());
   }

   public File getFile() {
      return this.optionsFile;
   }

   public String dumpOptionsForReport() {
      final List<Pair<String, Object>> $$0 = new ArrayList();
      this.processDumpedOptions(new Options.OptionAccess(this) {
         @Override
         public <T> void process(String $$0x, OptionInstance<T> $$1) {
            $$0.add(Pair.of($$0, $$1.get()));
         }
      });
      $$0.add(Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString)));
      $$0.add(Pair.of("glDebugVerbosity", this.glDebugVerbosity));
      $$0.add(Pair.of("overrideHeight", this.overrideHeight));
      $$0.add(Pair.of("overrideWidth", this.overrideWidth));
      $$0.add(Pair.of("syncChunkWrites", this.syncWrites));
      $$0.add(Pair.of("useNativeTransport", this.useNativeTransport));
      $$0.add(Pair.of("resourcePacks", this.resourcePacks));
      return (String)$$0.stream()
         .sorted(Comparator.comparing(Pair::getFirst))
         .map($$0x -> (String)$$0x.getFirst() + ": " + $$0x.getSecond())
         .collect(Collectors.joining(System.lineSeparator()));
   }

   public void setServerRenderDistance(int $$0) {
      this.serverRenderDistance = $$0;
   }

   public int getEffectiveRenderDistance() {
      return this.serverRenderDistance > 0 ? Math.min(this.renderDistance.get(), this.serverRenderDistance) : this.renderDistance.get();
   }

   private static Component pixelValueLabel(Component $$0, int $$1) {
      return Component.translatable("options.pixel_value", $$0, $$1);
   }

   private static Component percentValueLabel(Component $$0, double $$1) {
      return Component.translatable("options.percent_value", $$0, (int)($$1 * 100.0));
   }

   public static Component genericValueLabel(Component $$0, Component $$1) {
      return Component.translatable("options.generic_value", $$0, $$1);
   }

   public static Component genericValueLabel(Component $$0, int $$1) {
      return genericValueLabel($$0, Component.literal(Integer.toString($$1)));
   }

   public static Component genericValueOrOffLabel(Component $$0, int $$1) {
      return $$1 == 0 ? genericValueLabel($$0, CommonComponents.OPTION_OFF) : genericValueLabel($$0, $$1);
   }

   private static Component percentValueOrOffLabel(Component $$0, double $$1) {
      return $$1 == 0.0 ? genericValueLabel($$0, CommonComponents.OPTION_OFF) : percentValueLabel($$0, $$1);
   }

   interface FieldAccess extends Options.OptionAccess {
      int process(String var1, int var2);

      boolean process(String var1, boolean var2);

      String process(String var1, String var2);

      float process(String var1, float var2);

      <T> T process(String var1, T var2, Function<String, T> var3, Function<T, String> var4);
   }

   interface OptionAccess {
      <T> void process(String var1, OptionInstance<T> var2);
   }
}
