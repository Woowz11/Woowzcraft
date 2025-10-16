package net.minecraft.client;

import com.google.common.collect.ImmutableMap;
import com.google.common.math.LongMath;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.objects.Object2BooleanFunction;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class PeriodicNotificationManager
   extends SimplePreparableReloadListener<Map<String, List<PeriodicNotificationManager.Notification>>>
   implements AutoCloseable {
   private static final Codec<Map<String, List<PeriodicNotificationManager.Notification>>> CODEC = Codec.unboundedMap(
      Codec.STRING,
      RecordCodecBuilder.create(
            $$0 -> $$0.group(
                     Codec.LONG.optionalFieldOf("delay", Long.valueOf(0L)).forGetter(PeriodicNotificationManager.Notification::delay),
                     Codec.LONG.fieldOf("period").forGetter(PeriodicNotificationManager.Notification::period),
                     Codec.STRING.fieldOf("title").forGetter(PeriodicNotificationManager.Notification::title),
                     Codec.STRING.fieldOf("message").forGetter(PeriodicNotificationManager.Notification::message)
                  )
                  .apply($$0, PeriodicNotificationManager.Notification::new)
         )
         .listOf()
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ResourceLocation notifications;
   private final Object2BooleanFunction<String> selector;
   @Nullable
   private Timer timer;
   @Nullable
   private PeriodicNotificationManager.NotificationTask notificationTask;

   public PeriodicNotificationManager(ResourceLocation $$0, Object2BooleanFunction<String> $$1) {
      this.notifications = $$0;
      this.selector = $$1;
   }

   protected Map<String, List<PeriodicNotificationManager.Notification>> prepare(ResourceManager $$0, ProfilerFiller $$1) {
      try {
         Reader $$2 = $$0.openAsReader(this.notifications);

         Map var4;
         try {
            var4 = (Map)CODEC.parse(JsonOps.INSTANCE, StrictJsonParser.parse($$2)).result().orElseThrow();
         } catch (Throwable var7) {
            if ($$2 != null) {
               try {
                  $$2.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if ($$2 != null) {
            $$2.close();
         }

         return var4;
      } catch (Exception var8) {
         LOGGER.warn("Failed to load {}", this.notifications, var8);
         return ImmutableMap.of();
      }
   }

   protected void apply(Map<String, List<PeriodicNotificationManager.Notification>> $$0, ResourceManager $$1, ProfilerFiller $$2) {
      List<PeriodicNotificationManager.Notification> $$3 = (List)$$0.entrySet()
         .stream()
         .filter($$0x -> this.selector.apply((String)$$0x.getKey()))
         .map(Entry::getValue)
         .flatMap(Collection::stream)
         .collect(Collectors.toList());
      if ($$3.isEmpty()) {
         this.stopTimer();
      } else if ($$3.stream().anyMatch($$0x -> $$0x.period == 0L)) {
         Util.logAndPauseIfInIde("A periodic notification in " + this.notifications + " has a period of zero minutes");
         this.stopTimer();
      } else {
         long $$4 = this.calculateInitialDelay($$3);
         long $$5 = this.calculateOptimalPeriod($$3, $$4);
         if (this.timer == null) {
            this.timer = new Timer();
         }

         if (this.notificationTask == null) {
            this.notificationTask = new PeriodicNotificationManager.NotificationTask($$3, $$4, $$5);
         } else {
            this.notificationTask = this.notificationTask.reset($$3, $$5);
         }

         this.timer.scheduleAtFixedRate(this.notificationTask, TimeUnit.MINUTES.toMillis($$4), TimeUnit.MINUTES.toMillis($$5));
      }
   }

   public void close() {
      this.stopTimer();
   }

   private void stopTimer() {
      if (this.timer != null) {
         this.timer.cancel();
      }
   }

   private long calculateOptimalPeriod(List<PeriodicNotificationManager.Notification> $$0, long $$1) {
      return $$0.stream().mapToLong($$1x -> {
         long $$2 = $$1x.delay - $$1;
         return LongMath.gcd($$2, $$1x.period);
      }).reduce(LongMath::gcd).orElseThrow(() -> new IllegalStateException("Empty notifications from: " + this.notifications));
   }

   private long calculateInitialDelay(List<PeriodicNotificationManager.Notification> $$0) {
      return $$0.stream().mapToLong($$0x -> $$0x.delay).min().orElse(0L);
   }

   public static record Notification(long delay, long period, String title, String message) {
      final long delay;
      final long period;
      final String title;
      final String message;

      public Notification(final long param1, final long param3, final String param5, final String param6) {
         this.delay = $$0 != 0L ? $$0 : $$1;
         this.period = $$1;
         this.title = $$2;
         this.message = $$3;
      }
   }

   static class NotificationTask extends TimerTask {
      private final Minecraft minecraft = Minecraft.getInstance();
      private final List<PeriodicNotificationManager.Notification> notifications;
      private final long period;
      private final AtomicLong elapsed;

      public NotificationTask(List<PeriodicNotificationManager.Notification> $$0, long $$1, long $$2) {
         this.notifications = $$0;
         this.period = $$2;
         this.elapsed = new AtomicLong($$1);
      }

      public PeriodicNotificationManager.NotificationTask reset(List<PeriodicNotificationManager.Notification> $$0, long $$1) {
         this.cancel();
         return new PeriodicNotificationManager.NotificationTask($$0, this.elapsed.get(), $$1);
      }

      public void run() {
         long $$0 = this.elapsed.getAndAdd(this.period);
         long $$1 = this.elapsed.get();

         for(PeriodicNotificationManager.Notification $$2 : this.notifications) {
            if ($$0 >= $$2.delay) {
               long $$3 = $$0 / $$2.period;
               long $$4 = $$1 / $$2.period;
               if ($$3 != $$4) {
                  this.minecraft
                     .execute(
                        () -> SystemToast.add(
                              Minecraft.getInstance().getToastManager(),
                              SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                              Component.translatable($$2.title, $$3),
                              Component.translatable($$2.message, $$3)
                           )
                     );
                  return;
               }
            }
         }
      }
   }
}
