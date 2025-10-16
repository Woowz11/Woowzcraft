package net.minecraft.client.entity;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public class ClientMannequin extends Mannequin implements ClientAvatarEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final PlayerSkin DEFAULT_SKIN = DefaultPlayerSkin.get(Mannequin.DEFAULT_PROFILE.partialProfile());
   private final ClientAvatarState avatarState = new ClientAvatarState();
   @Nullable
   private CompletableFuture<Optional<PlayerSkin>> skinLookup;
   private PlayerSkin skin = DEFAULT_SKIN;
   private final PlayerSkinRenderCache skinRenderCache;

   public static void registerOverrides(PlayerSkinRenderCache $$0) {
      Mannequin.constructor = ($$1, $$2) -> (Mannequin)($$2 instanceof ClientLevel ? new ClientMannequin($$2, $$0) : new Mannequin($$1, $$2));
   }

   public ClientMannequin(Level $$0, PlayerSkinRenderCache $$1) {
      super($$0);
      this.skinRenderCache = $$1;
   }

   @Override
   public void tick() {
      super.tick();
      this.avatarState.tick(this.position(), this.getDeltaMovement());
      if (this.skinLookup != null && this.skinLookup.isDone()) {
         try {
            ((Optional)this.skinLookup.get()).ifPresent(this::setSkin);
            this.skinLookup = null;
         } catch (Exception var2) {
            LOGGER.error("Error when trying to look up skin", var2);
         }
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> $$0) {
      super.onSyncedDataUpdated($$0);
      if ($$0.equals(DATA_PROFILE)) {
         this.updateSkin();
      }
   }

   private void updateSkin() {
      if (this.skinLookup != null) {
         CompletableFuture<Optional<PlayerSkin>> $$0 = this.skinLookup;
         this.skinLookup = null;
         $$0.cancel(false);
      }

      this.skinLookup = this.skinRenderCache.lookup(this.getProfile()).thenApply($$0x -> $$0x.map(PlayerSkinRenderCache.RenderInfo::playerSkin));
   }

   @Override
   public ClientAvatarState avatarState() {
      return this.avatarState;
   }

   @Override
   public PlayerSkin getSkin() {
      return this.skin;
   }

   private void setSkin(PlayerSkin $$0) {
      this.skin = $$0;
   }

   @Nullable
   @Override
   public Component belowNameDisplay() {
      return this.getDescription();
   }

   @Nullable
   @Override
   public Parrot.Variant getParrotVariantOnShoulder(boolean $$0) {
      return null;
   }

   @Override
   public boolean showExtraEars() {
      return false;
   }
}
