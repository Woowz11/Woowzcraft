package net.minecraft.client.renderer;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

public class PlayerSkinRenderCache {
   public static final RenderType DEFAULT_PLAYER_SKIN_RENDER_TYPE = playerSkinRenderType(DefaultPlayerSkin.getDefaultSkin());
   public static final Duration CACHE_DURATION = Duration.ofMinutes(5L);
   private final LoadingCache<ResolvableProfile, CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>>> renderInfoCache = CacheBuilder.newBuilder()
      .expireAfterAccess(CACHE_DURATION)
      .build(
         new CacheLoader<ResolvableProfile, CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>>>() {
            public CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>> load(ResolvableProfile $$0) {
               return $$0.resolveProfile(PlayerSkinRenderCache.this.profileResolver)
                  .thenCompose(
                     $$1 -> PlayerSkinRenderCache.this.skinManager
                           .get($$1)
                           .thenApply($$2 -> $$2.map($$2x -> PlayerSkinRenderCache.this.new RenderInfo($$1, $$2x, $$0.skinPatch())))
                  );
            }
         }
      );
   private final LoadingCache<ResolvableProfile, PlayerSkinRenderCache.RenderInfo> defaultSkinCache = CacheBuilder.newBuilder()
      .expireAfterAccess(CACHE_DURATION)
      .build(new CacheLoader<ResolvableProfile, PlayerSkinRenderCache.RenderInfo>() {
         public PlayerSkinRenderCache.RenderInfo load(ResolvableProfile $$0) {
            GameProfile $$1 = $$0.partialProfile();
            return PlayerSkinRenderCache.this.new RenderInfo($$1, DefaultPlayerSkin.get($$1), $$0.skinPatch());
         }
      });
   final TextureManager textureManager;
   final SkinManager skinManager;
   final ProfileResolver profileResolver;

   public PlayerSkinRenderCache(TextureManager $$0, SkinManager $$1, ProfileResolver $$2) {
      this.textureManager = $$0;
      this.skinManager = $$1;
      this.profileResolver = $$2;
   }

   public PlayerSkinRenderCache.RenderInfo getOrDefault(ResolvableProfile $$0) {
      PlayerSkinRenderCache.RenderInfo $$1 = (PlayerSkinRenderCache.RenderInfo)((Optional)this.lookup($$0).getNow(Optional.empty())).orElse(null);
      return $$1 != null ? $$1 : this.defaultSkinCache.getUnchecked($$0);
   }

   public Supplier<PlayerSkinRenderCache.RenderInfo> createLookup(ResolvableProfile $$0) {
      PlayerSkinRenderCache.RenderInfo $$1 = this.defaultSkinCache.getUnchecked($$0);
      CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>> $$2 = (CompletableFuture)this.renderInfoCache.getUnchecked($$0);
      Optional<PlayerSkinRenderCache.RenderInfo> $$3 = (Optional)$$2.getNow(null);
      if ($$3 != null) {
         PlayerSkinRenderCache.RenderInfo $$4 = (PlayerSkinRenderCache.RenderInfo)$$3.orElse($$1);
         return () -> $$4;
      } else {
         return () -> (PlayerSkinRenderCache.RenderInfo)((Optional)$$2.getNow(Optional.empty())).orElse($$1);
      }
   }

   public CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>> lookup(ResolvableProfile $$0) {
      return (CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>>)this.renderInfoCache.getUnchecked($$0);
   }

   static RenderType playerSkinRenderType(PlayerSkin $$0) {
      return SkullBlockRenderer.getPlayerSkinRenderType($$0.body().texturePath());
   }

   public final class RenderInfo {
      private final GameProfile gameProfile;
      private final PlayerSkin playerSkin;
      @Nullable
      private RenderType itemRenderType;
      @Nullable
      private GpuTextureView textureView;
      @Nullable
      private GlyphRenderTypes glyphRenderTypes;

      public RenderInfo(final GameProfile param2, final PlayerSkin param3, final PlayerSkin.Patch param4) {
         this.gameProfile = $$1;
         this.playerSkin = $$2.with($$3);
      }

      public GameProfile gameProfile() {
         return this.gameProfile;
      }

      public PlayerSkin playerSkin() {
         return this.playerSkin;
      }

      public RenderType renderType() {
         if (this.itemRenderType == null) {
            this.itemRenderType = PlayerSkinRenderCache.playerSkinRenderType(this.playerSkin);
         }

         return this.itemRenderType;
      }

      public GpuTextureView textureView() {
         if (this.textureView == null) {
            this.textureView = PlayerSkinRenderCache.this.textureManager.getTexture(this.playerSkin.body().texturePath()).getTextureView();
         }

         return this.textureView;
      }

      public GlyphRenderTypes glyphRenderTypes() {
         if (this.glyphRenderTypes == null) {
            this.glyphRenderTypes = GlyphRenderTypes.createForColorTexture(this.playerSkin.body().texturePath());
         }

         return this.glyphRenderTypes;
      }

      public boolean equals(Object $$0) {
         if (this == $$0) {
            return true;
         } else {
            if ($$0 instanceof PlayerSkinRenderCache.RenderInfo $$1 && this.gameProfile.equals($$1.gameProfile) && this.playerSkin.equals($$1.playerSkin)) {
               return true;
            }

            return false;
         }
      }

      public int hashCode() {
         int $$0 = 1;
         $$0 = 31 * $$0 + this.gameProfile.hashCode();
         return 31 * $$0 + this.playerSkin.hashCode();
      }
   }
}
