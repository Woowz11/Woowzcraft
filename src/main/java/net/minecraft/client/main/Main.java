package net.minecraft.client.main;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.mojang.blaze3d.TracyBootstrap;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.util.UndashedUuid;
import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.Optionull;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.ClientBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;

public class Main {
   @DontObfuscate
   public static void main(String[] $$0) {
      OptionParser $$1 = new OptionParser();
      $$1.allowsUnrecognizedOptions();
      $$1.accepts("demo");
      $$1.accepts("disableMultiplayer");
      $$1.accepts("disableChat");
      $$1.accepts("fullscreen");
      $$1.accepts("checkGlErrors");
      OptionSpec<Void> $$2 = $$1.accepts("renderDebugLabels");
      OptionSpec<Void> $$3 = $$1.accepts("jfrProfile");
      OptionSpec<Void> $$4 = $$1.accepts("tracy");
      OptionSpec<Void> $$5 = $$1.accepts("tracyNoImages");
      OptionSpec<String> $$6 = $$1.accepts("quickPlayPath").withRequiredArg();
      OptionSpec<String> $$7 = $$1.accepts("quickPlaySingleplayer").withOptionalArg();
      OptionSpec<String> $$8 = $$1.accepts("quickPlayMultiplayer").withRequiredArg();
      OptionSpec<String> $$9 = $$1.accepts("quickPlayRealms").withRequiredArg();
      OptionSpec<File> $$10 = $$1.accepts("gameDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
      OptionSpec<File> $$11 = $$1.accepts("assetsDir").withRequiredArg().ofType(File.class);
      OptionSpec<File> $$12 = $$1.accepts("resourcePackDir").withRequiredArg().ofType(File.class);
      OptionSpec<String> $$13 = $$1.accepts("proxyHost").withRequiredArg();
      OptionSpec<Integer> $$14 = $$1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
      OptionSpec<String> $$15 = $$1.accepts("proxyUser").withRequiredArg();
      OptionSpec<String> $$16 = $$1.accepts("proxyPass").withRequiredArg();
      OptionSpec<String> $$17 = $$1.accepts("username").withRequiredArg().defaultsTo("Player" + System.currentTimeMillis() % 1000L);
      OptionSpec<Void> $$18 = $$1.accepts("offlineDeveloperMode");
      OptionSpec<String> $$19 = $$1.accepts("uuid").withRequiredArg();
      OptionSpec<String> $$20 = $$1.accepts("xuid").withOptionalArg().defaultsTo("");
      OptionSpec<String> $$21 = $$1.accepts("clientId").withOptionalArg().defaultsTo("");
      OptionSpec<String> $$22 = $$1.accepts("accessToken").withRequiredArg().required();
      OptionSpec<String> $$23 = $$1.accepts("version").withRequiredArg().required();
      OptionSpec<Integer> $$24 = $$1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
      OptionSpec<Integer> $$25 = $$1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
      OptionSpec<Integer> $$26 = $$1.accepts("fullscreenWidth").withRequiredArg().ofType(Integer.class);
      OptionSpec<Integer> $$27 = $$1.accepts("fullscreenHeight").withRequiredArg().ofType(Integer.class);
      OptionSpec<String> $$28 = $$1.accepts("assetIndex").withRequiredArg();
      OptionSpec<String> $$29 = $$1.accepts("versionType").withRequiredArg().defaultsTo("release");
      OptionSpec<String> $$30 = $$1.nonOptions();
      OptionSet $$31 = $$1.parse($$0);
      File $$32 = parseArgument($$31, $$10);
      String $$33 = parseArgument($$31, $$23);
      String $$34 = "Pre-bootstrap";

      Logger $$38;
      GameConfig $$64;
      try {
         if ($$31.has($$3)) {
            JvmProfiler.INSTANCE.start(Environment.CLIENT);
         }

         if ($$31.has($$4)) {
            TracyBootstrap.setup();
         }

         Stopwatch $$35 = Stopwatch.createStarted(Ticker.systemTicker());
         Stopwatch $$36 = Stopwatch.createStarted(Ticker.systemTicker());
         GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS, $$35);
         GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS, $$36);
         SharedConstants.tryDetectVersion();
         TracyClient.reportAppInfo("Minecraft Java Edition " + SharedConstants.getCurrentVersion().name());
         CompletableFuture<?> $$37 = DataFixers.optimize(DataFixTypes.TYPES_FOR_LEVEL_LIST);
         CrashReport.preload();
         $$38 = LogUtils.getLogger();
         $$34 = "Bootstrap";
         Bootstrap.bootStrap();
         ClientBootstrap.bootstrap();
         GameLoadTimesEvent.INSTANCE.setBootstrapTime(Bootstrap.bootstrapDuration.get());
         Bootstrap.validate();
         $$34 = "Argument parsing";
         List<String> $$39 = $$31.valuesOf($$30);
         if (!$$39.isEmpty()) {
            $$38.info("Completely ignored arguments: {}", $$39);
         }

         String $$40 = parseArgument($$31, $$13);
         Proxy $$41 = Proxy.NO_PROXY;
         if ($$40 != null) {
            try {
               $$41 = new Proxy(Type.SOCKS, new InetSocketAddress($$40, parseArgument($$31, $$14)));
            } catch (Exception var74) {
            }
         }

         final String $$42 = parseArgument($$31, $$15);
         final String $$43 = parseArgument($$31, $$16);
         if (!$$41.equals(Proxy.NO_PROXY) && stringHasValue($$42) && stringHasValue($$43)) {
            Authenticator.setDefault(new Authenticator() {
               protected PasswordAuthentication getPasswordAuthentication() {
                  return new PasswordAuthentication($$42, $$43.toCharArray());
               }
            });
         }

         int $$44 = parseArgument($$31, $$24);
         int $$45 = parseArgument($$31, $$25);
         OptionalInt $$46 = ofNullable(parseArgument($$31, $$26));
         OptionalInt $$47 = ofNullable(parseArgument($$31, $$27));
         boolean $$48 = $$31.has("fullscreen");
         boolean $$49 = $$31.has("demo");
         boolean $$50 = $$31.has("disableMultiplayer");
         boolean $$51 = $$31.has("disableChat");
         boolean $$52 = !$$31.has($$5);
         boolean $$53 = $$31.has($$2);
         String $$54 = parseArgument($$31, $$29);
         File $$55 = $$31.has($$11) ? parseArgument($$31, $$11) : new File($$32, "assets/");
         File $$56 = $$31.has($$12) ? parseArgument($$31, $$12) : new File($$32, "resourcepacks/");
         UUID $$57 = hasValidUuid($$19, $$31, $$38)
            ? UndashedUuid.fromStringLenient((String)$$19.value($$31))
            : UUIDUtil.createOfflinePlayerUUID((String)$$17.value($$31));
         String $$58 = $$31.has($$28) ? (String)$$28.value($$31) : null;
         String $$59 = $$31.valueOf($$20);
         String $$60 = $$31.valueOf($$21);
         String $$61 = parseArgument($$31, $$6);
         GameConfig.QuickPlayVariant $$62 = getQuickPlayVariant($$31, $$7, $$8, $$9);
         User $$63 = new User((String)$$17.value($$31), $$57, (String)$$22.value($$31), emptyStringToEmptyOptional($$59), emptyStringToEmptyOptional($$60));
         $$64 = new GameConfig(
            new GameConfig.UserData($$63, $$41),
            new DisplayData($$44, $$45, $$46, $$47, $$48),
            new GameConfig.FolderData($$32, $$56, $$55, $$58),
            new GameConfig.GameData($$49, $$33, $$54, $$50, $$51, $$52, $$53, $$31.has($$18)),
            new GameConfig.QuickPlayData($$61, $$62)
         );
         Util.startTimerHackThread();
         $$37.join();
      } catch (Throwable var75) {
         CrashReport $$66 = CrashReport.forThrowable(var75, $$34);
         CrashReportCategory $$67 = $$66.addCategory("Initialization");
         NativeModuleLister.addCrashSection($$67);
         Minecraft.fillReport(null, null, $$33, null, $$66);
         Minecraft.crash(null, $$32, $$66);
         return;
      }

      Thread $$70 = new Thread("Client Shutdown Thread") {
         public void run() {
            Minecraft $$0 = Minecraft.getInstance();
            if ($$0 != null) {
               IntegratedServer $$1 = $$0.getSingleplayerServer();
               if ($$1 != null) {
                  $$1.halt(true);
               }
            }
         }
      };
      $$70.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler($$38));
      Runtime.getRuntime().addShutdownHook($$70);
      Minecraft $$71 = null;

      try {
         Thread.currentThread().setName("Render thread");
         RenderSystem.initRenderThread();
         $$71 = new Minecraft($$64);
      } catch (SilentInitException var72) {
         Util.shutdownExecutors();
         $$38.warn("Failed to create window: ", var72);
         return;
      } catch (Throwable var73) {
         CrashReport $$74 = CrashReport.forThrowable(var73, "Initializing game");
         CrashReportCategory $$75 = $$74.addCategory("Initialization");
         NativeModuleLister.addCrashSection($$75);
         Minecraft.fillReport($$71, null, $$64.game.launchVersion, null, $$74);
         Minecraft.crash($$71, $$64.location.gameDirectory, $$74);
         return;
      }

      Minecraft $$76 = $$71;
      $$71.run();

      try {
         $$76.stop();
      } finally {
         $$71.destroy();
      }
   }

   private static GameConfig.QuickPlayVariant getQuickPlayVariant(OptionSet $$0, OptionSpec<String> $$1, OptionSpec<String> $$2, OptionSpec<String> $$3) {
      long $$4 = Stream.of($$1, $$2, $$3).filter($$0::has).count();
      if ($$4 == 0L) {
         return GameConfig.QuickPlayVariant.DISABLED;
      } else if ($$4 > 1L) {
         throw new IllegalArgumentException("Only one quick play option can be specified");
      } else if ($$0.has($$1)) {
         String $$5 = unescapeJavaArgument(parseArgument($$0, $$1));
         return new GameConfig.QuickPlaySinglePlayerData($$5);
      } else if ($$0.has($$2)) {
         String $$6 = unescapeJavaArgument(parseArgument($$0, $$2));
         return Optionull.mapOrDefault($$6, GameConfig.QuickPlayMultiplayerData::new, GameConfig.QuickPlayVariant.DISABLED);
      } else if ($$0.has($$3)) {
         String $$7 = unescapeJavaArgument(parseArgument($$0, $$3));
         return Optionull.mapOrDefault($$7, GameConfig.QuickPlayRealmsData::new, GameConfig.QuickPlayVariant.DISABLED);
      } else {
         return GameConfig.QuickPlayVariant.DISABLED;
      }
   }

   @Nullable
   private static String unescapeJavaArgument(@Nullable String $$0) {
      return $$0 == null ? null : StringEscapeUtils.unescapeJava($$0);
   }

   private static Optional<String> emptyStringToEmptyOptional(String $$0) {
      return $$0.isEmpty() ? Optional.empty() : Optional.of($$0);
   }

   private static OptionalInt ofNullable(@Nullable Integer $$0) {
      return $$0 != null ? OptionalInt.of($$0) : OptionalInt.empty();
   }

   @Nullable
   private static <T> T parseArgument(OptionSet $$0, OptionSpec<T> $$1) {
      try {
         return $$0.valueOf($$1);
      } catch (Throwable var5) {
         if ($$1 instanceof ArgumentAcceptingOptionSpec $$3) {
            List<T> $$4 = $$3.defaultValues();
            if (!$$4.isEmpty()) {
               return (T)$$4.get(0);
            }
         }

         throw var5;
      }
   }

   private static boolean stringHasValue(@Nullable String $$0) {
      return $$0 != null && !$$0.isEmpty();
   }

   private static boolean hasValidUuid(OptionSpec<String> $$0, OptionSet $$1, Logger $$2) {
      return $$1.has($$0) && isUuidValid($$0, $$1, $$2);
   }

   private static boolean isUuidValid(OptionSpec<String> $$0, OptionSet $$1, Logger $$2) {
      try {
         UndashedUuid.fromStringLenient((String)$$0.value($$1));
         return true;
      } catch (IllegalArgumentException var4) {
         $$2.warn("Invalid UUID: '{}", $$0.value($$1));
         return false;
      }
   }

   static {
      System.setProperty("java.awt.headless", "true");
   }
}
