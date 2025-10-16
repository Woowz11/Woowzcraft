package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

public abstract class AbstractClientPlayer extends Player implements ClientAvatarEntity {
   @Nullable
   private PlayerInfo playerInfo;
   private final boolean showExtraEars;
   private final ClientAvatarState clientAvatarState = new ClientAvatarState();

   public AbstractClientPlayer(ClientLevel $$0, GameProfile $$1) {
      super($$0, $$1);
      this.showExtraEars = "deadmau5".equals(this.getGameProfile().name());
   }

   @Nullable
   @Override
   public GameType gameMode() {
      PlayerInfo $$0 = this.getPlayerInfo();
      return $$0 != null ? $$0.getGameMode() : null;
   }

   @Nullable
   protected PlayerInfo getPlayerInfo() {
      if (this.playerInfo == null) {
         this.playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getUUID());
      }

      return this.playerInfo;
   }

   @Override
   public void tick() {
      this.clientAvatarState.tick(this.position(), this.getDeltaMovement());
      super.tick();
   }

   protected void addWalkedDistance(float $$0) {
      this.clientAvatarState.addWalkDistance($$0);
   }

   @Override
   public ClientAvatarState avatarState() {
      return this.clientAvatarState;
   }

   @Nullable
   @Override
   public Component belowNameDisplay() {
      Scoreboard $$0 = this.level().getScoreboard();
      Objective $$1 = $$0.getDisplayObjective(DisplaySlot.BELOW_NAME);
      if ($$1 != null) {
         ReadOnlyScoreInfo $$2 = $$0.getPlayerScoreInfo(this, $$1);
         Component $$3 = ReadOnlyScoreInfo.safeFormatValue($$2, $$1.numberFormatOrDefault(StyledFormat.NO_STYLE));
         return Component.empty().append($$3).append(CommonComponents.SPACE).append($$1.getDisplayName());
      } else {
         return null;
      }
   }

   @Override
   public PlayerSkin getSkin() {
      PlayerInfo $$0 = this.getPlayerInfo();
      return $$0 == null ? DefaultPlayerSkin.get(this.getUUID()) : $$0.getSkin();
   }

   @Nullable
   @Override
   public Parrot.Variant getParrotVariantOnShoulder(boolean $$0) {
      return (Parrot.Variant)($$0 ? this.getShoulderParrotLeft() : this.getShoulderParrotRight()).orElse(null);
   }

   @Override
   public void rideTick() {
      super.rideTick();
      this.avatarState().resetBob();
   }

   @Override
   public void aiStep() {
      this.updateBob();
      super.aiStep();
   }

   protected void updateBob() {
      float $$1;
      if (this.onGround() && !this.isDeadOrDying() && !this.isSwimming()) {
         $$1 = Math.min(0.1F, (float)this.getDeltaMovement().horizontalDistance());
      } else {
         $$1 = 0.0F;
      }

      this.avatarState().updateBob($$1);
   }

   public float getFieldOfViewModifier(boolean $$0, float $$1) {
      float $$2 = 1.0F;
      if (this.getAbilities().flying) {
         $$2 *= 1.1F;
      }

      float $$3 = this.getAbilities().getWalkingSpeed();
      if ($$3 != 0.0F) {
         float $$4 = (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) / $$3;
         $$2 *= ($$4 + 1.0F) / 2.0F;
      }

      if (this.isUsingItem()) {
         if (this.getUseItem().is(Items.BOW)) {
            float $$5 = Math.min((float)this.getTicksUsingItem() / 20.0F, 1.0F);
            $$2 *= 1.0F - Mth.square($$5) * 0.15F;
         } else if ($$0 && this.isScoping()) {
            return 0.1F;
         }
      }

      return Mth.lerp($$1, 1.0F, $$2);
   }

   @Override
   public boolean showExtraEars() {
      return this.showExtraEars;
   }
}
