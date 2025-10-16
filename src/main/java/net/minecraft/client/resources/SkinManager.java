package net.minecraft.client.resources;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.hash.Hashing;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.SignatureState;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.properties.Property;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Services;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.slf4j.Logger;

public class SkinManager {
   static final Logger LOGGER = LogUtils.getLogger();
   private final Services services;
   final SkinTextureDownloader skinTextureDownloader;
   private final LoadingCache<SkinManager.CacheKey, CompletableFuture<Optional<PlayerSkin>>> skinCache;
   private final SkinManager.TextureCache skinTextures;
   private final SkinManager.TextureCache capeTextures;
   private final SkinManager.TextureCache elytraTextures;

   public SkinManager(Path $$0, final Services $$1, SkinTextureDownloader $$2, final Executor $$3) {
      this.services = $$1;
      this.skinTextureDownloader = $$2;
      this.skinTextures = new SkinManager.TextureCache($$0, Type.SKIN);
      this.capeTextures = new SkinManager.TextureCache($$0, Type.CAPE);
      this.elytraTextures = new SkinManager.TextureCache($$0, Type.ELYTRA);
      this.skinCache = CacheBuilder.newBuilder()
         .expireAfterAccess(Duration.ofSeconds(15L))
         .build(
            new CacheLoader<SkinManager.CacheKey, CompletableFuture<Optional<PlayerSkin>>>() {
               public CompletableFuture<Optional<PlayerSkin>> load(SkinManager.CacheKey $$0) {
                  return CompletableFuture.supplyAsync(() -> {
                        Property $$2 = $$0.packedTextures();
                        if ($$2 == null) {
                           return MinecraftProfileTextures.EMPTY;
                        } else {
                           MinecraftProfileTextures $$3xxx = $$1.sessionService().unpackTextures($$2);
                           if ($$3xxx.signatureState() == SignatureState.INVALID) {
                              SkinManager.LOGGER.warn("Profile contained invalid signature for textures property (profile id: {})", $$0.profileId());
                           }
         
                           return $$3xxx;
                        }
                     }, Util.backgroundExecutor().forName("unpackSkinTextures"))
                     .thenComposeAsync($$1xx -> SkinManager.this.registerTextures($$0.profileId(), $$1xx), $$3)
                     .handle(($$1xx, $$2) -> {
                        if ($$2 != null) {
                           SkinManager.LOGGER.warn("Failed to load texture for profile {}", $$0.profileId, $$2);
                        }
         
                        return Optional.ofNullable($$1xx);
                     });
               }
            }
         );
   }

   public Supplier<PlayerSkin> createLookup(GameProfile $$0, boolean $$1) {
      CompletableFuture<Optional<PlayerSkin>> $$2 = this.get($$0);
      PlayerSkin $$3 = DefaultPlayerSkin.get($$0);
      if (SharedConstants.DEBUG_DEFAULT_SKIN_OVERRIDE) {
         return () -> $$3;
      } else {
         Optional<PlayerSkin> $$4 = (Optional)$$2.getNow(null);
         if ($$4 != null) {
            PlayerSkin $$5 = (PlayerSkin)$$4.filter($$1x -> !$$1 || $$1x.secure()).orElse($$3);
            return () -> $$5;
         } else {
            return () -> (PlayerSkin)((Optional)$$2.getNow(Optional.empty())).filter($$1xx -> !$$1 || $$1xx.secure()).orElse($$3);
         }
      }
   }

   public CompletableFuture<Optional<PlayerSkin>> get(GameProfile $$0) {
      if (SharedConstants.DEBUG_DEFAULT_SKIN_OVERRIDE) {
         PlayerSkin $$1 = DefaultPlayerSkin.get($$0);
         return CompletableFuture.completedFuture(Optional.of($$1));
      } else {
         Property $$2 = this.services.sessionService().getPackedTextures($$0);
         return (CompletableFuture<Optional<PlayerSkin>>)this.skinCache.getUnchecked(new SkinManager.CacheKey($$0.id(), $$2));
      }
   }

   CompletableFuture<PlayerSkin> registerTextures(UUID $$0, MinecraftProfileTextures $$1) {
      MinecraftProfileTexture $$2 = $$1.skin();
      CompletableFuture<ClientAsset.Texture> $$3;
      PlayerModelType $$4;
      if ($$2 != null) {
         $$3 = this.skinTextures.getOrLoad($$2);
         $$4 = PlayerModelType.byLegacyServicesName($$2.getMetadata("model"));
      } else {
         PlayerSkin $$5 = DefaultPlayerSkin.get($$0);
         $$3 = CompletableFuture.completedFuture($$5.body());
         $$4 = $$5.model();
      }

      MinecraftProfileTexture $$8 = $$1.cape();
      CompletableFuture<ClientAsset.Texture> $$9 = $$8 != null ? this.capeTextures.getOrLoad($$8) : CompletableFuture.completedFuture(null);
      MinecraftProfileTexture $$10 = $$1.elytra();
      CompletableFuture<ClientAsset.Texture> $$11 = $$10 != null ? this.elytraTextures.getOrLoad($$10) : CompletableFuture.completedFuture(null);
      return CompletableFuture.allOf($$3, $$9, $$11)
         .thenApply(
            $$5 -> new PlayerSkin(
                  (ClientAsset.Texture)$$3.join(),
                  (ClientAsset.Texture)$$9.join(),
                  (ClientAsset.Texture)$$11.join(),
                  $$4,
                  $$1.signatureState() == SignatureState.SIGNED
               )
         );
   }

   static record CacheKey(UUID profileId, @Nullable Property packedTextures) {
      final UUID profileId;
   }

   class TextureCache {
      private final Path root;
      private final Type type;
      private final Map<String, CompletableFuture<ClientAsset.Texture>> textures = new Object2ObjectOpenHashMap();

      TextureCache(final Path param2, final Type param3) {
         this.root = $$0;
         this.type = $$1;
      }

      public CompletableFuture<ClientAsset.Texture> getOrLoad(MinecraftProfileTexture $$0) {
         String $$1 = $$0.getHash();
         CompletableFuture<ClientAsset.Texture> $$2 = (CompletableFuture)this.textures.get($$1);
         if ($$2 == null) {
            $$2 = this.registerTexture($$0);
            this.textures.put($$1, $$2);
         }

         return $$2;
      }

      private CompletableFuture<ClientAsset.Texture> registerTexture(MinecraftProfileTexture $$0) {
         String $$1 = Hashing.sha1().hashUnencodedChars($$0.getHash()).toString();
         ResourceLocation $$2 = this.getTextureLocation($$1);
         Path $$3 = this.root.resolve($$1.length() > 2 ? $$1.substring(0, 2) : "xx").resolve($$1);
         return SkinManager.this.skinTextureDownloader.downloadAndRegisterSkin($$2, $$3, $$0.getUrl(), this.type == Type.SKIN);
      }

      private ResourceLocation getTextureLocation(String $$0) {
         String $$1 = switch(this.type) {
            case SKIN -> "skins";
            case CAPE -> "capes";
            case ELYTRA -> "elytra";
            default -> throw new MatchException(null, null);
         };
         return ResourceLocation.withDefaultNamespace($$1 + "/" + $$0);
      }
   }
}
