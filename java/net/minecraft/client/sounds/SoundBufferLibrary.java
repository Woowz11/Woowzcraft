package net.minecraft.client.sounds;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.audio.SoundBuffer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

public class SoundBufferLibrary {
   private final ResourceProvider resourceManager;
   private final Map<ResourceLocation, CompletableFuture<SoundBuffer>> cache = Maps.newHashMap();

   public SoundBufferLibrary(ResourceProvider $$0) {
      this.resourceManager = $$0;
   }

   public CompletableFuture<SoundBuffer> getCompleteBuffer(ResourceLocation $$0) {
      return (CompletableFuture<SoundBuffer>)this.cache.computeIfAbsent($$0, $$0x -> CompletableFuture.supplyAsync(() -> {
            try {
               InputStream $$1 = this.resourceManager.open($$0x);

               SoundBuffer var5;
               try {
                  FiniteAudioStream $$2 = new JOrbisAudioStream($$1);

                  try {
                     ByteBuffer $$3 = $$2.readAll();
                     var5 = new SoundBuffer($$3, $$2.getFormat());
                  } catch (Throwable var8) {
                     try {
                        $$2.close();
                     } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                     }

                     throw var8;
                  }

                  $$2.close();
               } catch (Throwable var9) {
                  if ($$1 != null) {
                     try {
                        $$1.close();
                     } catch (Throwable var6) {
                        var9.addSuppressed(var6);
                     }
                  }

                  throw var9;
               }

               if ($$1 != null) {
                  $$1.close();
               }

               return var5;
            } catch (IOException var10) {
               throw new CompletionException(var10);
            }
         }, Util.nonCriticalIoPool()));
   }

   public CompletableFuture<AudioStream> getStream(ResourceLocation $$0, boolean $$1) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            InputStream $$2 = this.resourceManager.open($$0);
            return (AudioStream)($$1 ? new LoopingAudioStream(JOrbisAudioStream::new, $$2) : new JOrbisAudioStream($$2));
         } catch (IOException var4) {
            throw new CompletionException(var4);
         }
      }, Util.nonCriticalIoPool());
   }

   public void clear() {
      this.cache.values().forEach($$0 -> $$0.thenAccept(SoundBuffer::discardAlBuffer));
      this.cache.clear();
   }

   public CompletableFuture<?> preload(Collection<Sound> $$0) {
      return CompletableFuture.allOf(
         (CompletableFuture[])$$0.stream().map($$0x -> this.getCompleteBuffer($$0x.getPath())).toArray($$0x -> new CompletableFuture[$$0x])
      );
   }
}
