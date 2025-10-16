package net.minecraft.client.resources.model;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.DataResult.Error;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.ClientRegistryLayer;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.PlaceholderLookupProvider;
import net.minecraft.util.StrictJsonParser;
import org.slf4j.Logger;

public class ClientItemInfoLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter LISTER = FileToIdConverter.json("items");

   public static CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> scheduleLoad(ResourceManager $$0, Executor $$1) {
      RegistryAccess.Frozen $$2 = ClientRegistryLayer.createRegistryAccess().compositeAccess();
      return CompletableFuture.supplyAsync(() -> LISTER.listMatchingResources($$0), $$1)
         .thenCompose(
            $$2x -> {
               List<CompletableFuture<ClientItemInfoLoader.PendingLoad>> $$3 = new ArrayList($$2x.size());
               $$2x.forEach(
                  ($$3x, $$4) -> $$3.add(
                        CompletableFuture.supplyAsync(
                           () -> {
                              ResourceLocation $$3xxx = LISTER.fileToId($$3x);
               
                              try {
                                 Reader $$4xx = $$4.openAsReader();
               
                                 ClientItemInfoLoader.PendingLoad var8;
                                 try {
                                    PlaceholderLookupProvider $$5 = new PlaceholderLookupProvider($$2);
                                    DynamicOps<JsonElement> $$6 = $$5.createSerializationContext(JsonOps.INSTANCE);
                                    ClientItem $$7 = (ClientItem)ClientItem.CODEC
                                       .parse($$6, StrictJsonParser.parse($$4xx))
                                       .ifError(
                                          $$2xxxx -> LOGGER.error(
                                                "Couldn't parse item model '{}' from pack '{}': {}", $$3xx, $$4.sourcePackId(), $$2xxxx.message()
                                             )
                                       )
                                       .result()
                                       .map($$1xxxx -> $$5.hasRegisteredPlaceholders() ? $$1xxxx.withRegistrySwapper($$5.createSwapper()) : $$1xxxx)
                                       .orElse(null);
                                    var8 = new ClientItemInfoLoader.PendingLoad($$3xxx, $$7);
                                 } catch (Throwable var10) {
                                    if ($$4xx != null) {
                                       try {
                                          $$4xx.close();
                                       } catch (Throwable var9) {
                                          var10.addSuppressed(var9);
                                       }
                                    }
               
                                    throw var10;
                                 }
               
                                 if ($$4xx != null) {
                                    $$4xx.close();
                                 }
               
                                 return var8;
                              } catch (Exception var11) {
                                 LOGGER.error("Failed to open item model {} from pack '{}'", $$3x, $$4.sourcePackId(), var11);
                                 return new ClientItemInfoLoader.PendingLoad($$3xxx, null);
                              }
                           },
                           $$1
                        )
                     )
               );
               return Util.sequence($$3).thenApply($$0xx -> {
                  Map<ResourceLocation, ClientItem> $$1xxx = new HashMap();
      
                  for(ClientItemInfoLoader.PendingLoad $$2xxx : $$0xx) {
                     if ($$2xxx.clientItemInfo != null) {
                        $$1xxx.put($$2xxx.id, $$2xxx.clientItemInfo);
                     }
                  }
      
                  return new ClientItemInfoLoader.LoadedClientInfos($$1xxx);
               });
            }
         );
   }

   public static record LoadedClientInfos(Map<ResourceLocation, ClientItem> contents) {
   }

   static record PendingLoad(ResourceLocation id, @Nullable ClientItem clientItemInfo) {
      final ResourceLocation id;
      @Nullable
      final ClientItem clientItemInfo;
   }
}
