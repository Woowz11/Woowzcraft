package net.minecraft.client.sounds;

import java.util.concurrent.locks.LockSupport;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.util.thread.BlockableEventLoop;

public class SoundEngineExecutor extends BlockableEventLoop<Runnable> {
   private Thread thread = this.createThread();
   private volatile boolean shutdown;

   public SoundEngineExecutor() {
      super("Sound executor");
   }

   private Thread createThread() {
      Thread $$0 = new Thread(this::run);
      $$0.setDaemon(true);
      $$0.setName("Sound engine");
      $$0.setUncaughtExceptionHandler(
         ($$0x, $$1) -> Minecraft.getInstance().delayCrash(CrashReport.forThrowable($$1, "Uncaught exception on thread: " + $$0x.getName()))
      );
      $$0.start();
      return $$0;
   }

   @Override
   public Runnable wrapRunnable(Runnable $$0) {
      return $$0;
   }

   @Override
   public void schedule(Runnable $$0) {
      if (!this.shutdown) {
         super.schedule($$0);
      }
   }

   @Override
   protected boolean shouldRun(Runnable $$0) {
      return !this.shutdown;
   }

   @Override
   protected Thread getRunningThread() {
      return this.thread;
   }

   private void run() {
      while(!this.shutdown) {
         this.managedBlock(() -> this.shutdown);
      }
   }

   @Override
   protected void waitForTasks() {
      LockSupport.park("waiting for tasks");
   }

   public void shutDown() {
      this.shutdown = true;
      this.dropAllTasks();
      this.thread.interrupt();

      try {
         this.thread.join();
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
      }
   }

   public void startUp() {
      this.shutdown = false;
      this.thread = this.createThread();
   }
}
