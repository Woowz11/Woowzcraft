package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public abstract class ResettingWorldTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final long serverId;
   private final Component title;
   private final Runnable callback;

   public ResettingWorldTask(long $$0, Component $$1, Runnable $$2) {
      this.serverId = $$0;
      this.title = $$1;
      this.callback = $$2;
   }

   protected abstract void sendResetRequest(RealmsClient var1, long var2) throws RealmsServiceException;

   public void run() {
      RealmsClient $$0 = RealmsClient.getOrCreate();
      int $$1 = 0;

      while($$1 < 25) {
         try {
            if (this.aborted()) {
               return;
            }

            this.sendResetRequest($$0, this.serverId);
            if (this.aborted()) {
               return;
            }

            this.callback.run();
            return;
         } catch (RetryCallException var4) {
            if (this.aborted()) {
               return;
            }

            pause((long)var4.delaySeconds);
            ++$$1;
         } catch (Exception var5) {
            if (this.aborted()) {
               return;
            }

            LOGGER.error("Couldn't reset world");
            this.error(var5);
            return;
         }
      }
   }

   @Override
   public Component getTitle() {
      return this.title;
   }
}
