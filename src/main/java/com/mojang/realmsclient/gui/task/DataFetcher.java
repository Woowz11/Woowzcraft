package com.mojang.realmsclient.gui.task;

import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.util.TimeSource;
import org.slf4j.Logger;

public class DataFetcher {
   static final Logger LOGGER = LogUtils.getLogger();
   final Executor executor;
   final TimeUnit resolution;
   final TimeSource timeSource;

   public DataFetcher(Executor $$0, TimeUnit $$1, TimeSource $$2) {
      this.executor = $$0;
      this.resolution = $$1;
      this.timeSource = $$2;
   }

   public <T> DataFetcher.Task<T> createTask(String $$0, Callable<T> $$1, Duration $$2, RepeatedDelayStrategy $$3) {
      long $$4 = this.resolution.convert($$2);
      if ($$4 == 0L) {
         throw new IllegalArgumentException("Period of " + $$2 + " too short for selected resolution of " + this.resolution);
      } else {
         return new DataFetcher.Task<>($$0, $$1, $$4, $$3);
      }
   }

   public DataFetcher.Subscription createSubscription() {
      return new DataFetcher.Subscription();
   }

   static record ComputationResult<T>(Either<T, Exception> value, long time) {
      final long time;
   }

   class SubscribedTask<T> {
      private final DataFetcher.Task<T> task;
      private final Consumer<T> output;
      private long lastCheckTime = -1L;

      SubscribedTask(final DataFetcher.Task<T> param1, final Consumer<T> param2, final Consumer param3) {
         this.task = $$0;
         this.output = $$1;
      }

      void update(long $$0) {
         this.task.updateIfNeeded($$0);
         this.runCallbackIfNeeded();
      }

      void runCallbackIfNeeded() {
         DataFetcher.SuccessfulComputationResult<T> $$0 = this.task.lastResult;
         if ($$0 != null && this.lastCheckTime < $$0.time) {
            this.output.accept($$0.value);
            this.lastCheckTime = $$0.time;
         }
      }

      void runCallback() {
         DataFetcher.SuccessfulComputationResult<T> $$0 = this.task.lastResult;
         if ($$0 != null) {
            this.output.accept($$0.value);
            this.lastCheckTime = $$0.time;
         }
      }

      void reset() {
         this.task.reset();
         this.lastCheckTime = -1L;
      }
   }

   public class Subscription {
      private final List<DataFetcher.SubscribedTask<?>> subscriptions = new ArrayList();

      public <T> void subscribe(DataFetcher.Task<T> $$0, Consumer<T> $$1) {
         DataFetcher.SubscribedTask<T> $$2 = DataFetcher.this.new SubscribedTask<>(DataFetcher.this, $$0, $$1);
         this.subscriptions.add($$2);
         $$2.runCallbackIfNeeded();
      }

      public void forceUpdate() {
         for(DataFetcher.SubscribedTask<?> $$0 : this.subscriptions) {
            $$0.runCallback();
         }
      }

      public void tick() {
         for(DataFetcher.SubscribedTask<?> $$0 : this.subscriptions) {
            $$0.update(DataFetcher.this.timeSource.get(DataFetcher.this.resolution));
         }
      }

      public void reset() {
         for(DataFetcher.SubscribedTask<?> $$0 : this.subscriptions) {
            $$0.reset();
         }
      }
   }

   static record SuccessfulComputationResult<T>(T value, long time) {
      final T value;
      final long time;
   }

   public class Task<T> {
      private final String id;
      private final Callable<T> updater;
      private final long period;
      private final RepeatedDelayStrategy repeatStrategy;
      @Nullable
      private CompletableFuture<DataFetcher.ComputationResult<T>> pendingTask;
      @Nullable
      DataFetcher.SuccessfulComputationResult<T> lastResult;
      private long nextUpdate = -1L;

      Task(final String param2, final Callable<T> param3, final long param4, final RepeatedDelayStrategy param6) {
         this.id = $$1;
         this.updater = $$2;
         this.period = $$3;
         this.repeatStrategy = $$4;
      }

      void updateIfNeeded(long $$0) {
         if (this.pendingTask != null) {
            DataFetcher.ComputationResult<T> $$1 = (DataFetcher.ComputationResult)this.pendingTask.getNow(null);
            if ($$1 == null) {
               return;
            }

            this.pendingTask = null;
            long $$2 = $$1.time;
            $$1.value().ifLeft($$1x -> {
               this.lastResult = new DataFetcher.SuccessfulComputationResult<>((T)$$1x, $$2);
               this.nextUpdate = $$2 + this.period * this.repeatStrategy.delayCyclesAfterSuccess();
            }).ifRight($$1x -> {
               long $$2xx = this.repeatStrategy.delayCyclesAfterFailure();
               DataFetcher.LOGGER.warn("Failed to process task {}, will repeat after {} cycles", this.id, $$2xx, $$1x);
               this.nextUpdate = $$2 + this.period * $$2xx;
            });
         }

         if (this.nextUpdate <= $$0) {
            this.pendingTask = CompletableFuture.supplyAsync(() -> {
               try {
                  T $$0xx = (T)this.updater.call();
                  long $$1xx = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                  return new DataFetcher.ComputationResult(Either.left($$0xx), $$1xx);
               } catch (Exception var4xx) {
                  long $$3 = DataFetcher.this.timeSource.get(DataFetcher.this.resolution);
                  return new DataFetcher.ComputationResult(Either.right(var4xx), $$3);
               }
            }, DataFetcher.this.executor);
         }
      }

      public void reset() {
         this.pendingTask = null;
         this.lastResult = null;
         this.nextUpdate = -1L;
      }
   }
}
