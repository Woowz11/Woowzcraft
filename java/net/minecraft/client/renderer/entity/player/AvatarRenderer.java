package net.minecraft.client.renderer.entity.player;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class AvatarRenderer<AvatarlikeEntity extends Avatar & ClientAvatarEntity> extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
   public AvatarRenderer(EntityRendererProvider.Context $$0, boolean $$1) {
      super($$0, new PlayerModel($$0.bakeLayer($$1 ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), $$1), 0.5F);
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            ArmorModelSet.bake($$1 ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, $$0.getModelSet(), $$1x -> new PlayerModel($$1x, $$1)),
            $$0.getEquipmentRenderer()
         )
      );
      this.addLayer(new PlayerItemInHandLayer<>(this));
      this.addLayer(new ArrowLayer<>(this, $$0));
      this.addLayer(new Deadmau5EarsLayer(this, $$0.getModelSet()));
      this.addLayer(new CapeLayer(this, $$0.getModelSet(), $$0.getEquipmentAssets()));
      this.addLayer(new CustomHeadLayer<>(this, $$0.getModelSet(), $$0.getPlayerSkinRenderCache()));
      this.addLayer(new WingsLayer<>(this, $$0.getModelSet(), $$0.getEquipmentRenderer()));
      this.addLayer(new ParrotOnShoulderLayer(this, $$0.getModelSet()));
      this.addLayer(new SpinAttackEffectLayer(this, $$0.getModelSet()));
      this.addLayer(new BeeStingerLayer<>(this, $$0));
   }

   protected boolean shouldRenderLayers(AvatarRenderState $$0) {
      return !$$0.isSpectator;
   }

   public Vec3 getRenderOffset(AvatarRenderState $$0) {
      Vec3 $$1 = super.getRenderOffset($$0);
      return $$0.isCrouching ? $$1.add(0.0, (double)($$0.scale * -2.0F) / 16.0, 0.0) : $$1;
   }

   private static HumanoidModel.ArmPose getArmPose(Avatar $$0, HumanoidArm $$1) {
      ItemStack $$2 = $$0.getItemInHand(InteractionHand.MAIN_HAND);
      ItemStack $$3 = $$0.getItemInHand(InteractionHand.OFF_HAND);
      HumanoidModel.ArmPose $$4 = getArmPose($$0, $$2, InteractionHand.MAIN_HAND);
      HumanoidModel.ArmPose $$5 = getArmPose($$0, $$3, InteractionHand.OFF_HAND);
      if ($$4.isTwoHanded()) {
         $$5 = $$3.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
      }

      return $$0.getMainArm() == $$1 ? $$4 : $$5;
   }

   private static HumanoidModel.ArmPose getArmPose(Avatar $$0, ItemStack $$1, InteractionHand $$2) {
      if ($$1.isEmpty()) {
         return HumanoidModel.ArmPose.EMPTY;
      } else if (!$$0.swinging && $$1.is(Items.CROSSBOW) && CrossbowItem.isCharged($$1)) {
         return HumanoidModel.ArmPose.CROSSBOW_HOLD;
      } else {
         if ($$0.getUsedItemHand() == $$2 && $$0.getUseItemRemainingTicks() > 0) {
            ItemUseAnimation $$3 = $$1.getUseAnimation();
            if ($$3 == ItemUseAnimation.BLOCK) {
               return HumanoidModel.ArmPose.BLOCK;
            }

            if ($$3 == ItemUseAnimation.BOW) {
               return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }

            if ($$3 == ItemUseAnimation.SPEAR) {
               return HumanoidModel.ArmPose.THROW_SPEAR;
            }

            if ($$3 == ItemUseAnimation.CROSSBOW) {
               return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            }

            if ($$3 == ItemUseAnimation.SPYGLASS) {
               return HumanoidModel.ArmPose.SPYGLASS;
            }

            if ($$3 == ItemUseAnimation.TOOT_HORN) {
               return HumanoidModel.ArmPose.TOOT_HORN;
            }

            if ($$3 == ItemUseAnimation.BRUSH) {
               return HumanoidModel.ArmPose.BRUSH;
            }
         }

         return HumanoidModel.ArmPose.ITEM;
      }
   }

   public ResourceLocation getTextureLocation(AvatarRenderState $$0) {
      return $$0.skin.body().texturePath();
   }

   protected void scale(AvatarRenderState $$0, PoseStack $$1) {
      float $$2 = 0.9375F;
      $$1.scale(0.9375F, 0.9375F, 0.9375F);
   }

   protected void submitNameTag(AvatarRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      int $$4 = $$0.showExtraEars ? -10 : 0;
      if ($$0.scoreText != null) {
         $$2.submitNameTag($$1, $$0.nameTagAttachment, $$4, $$0.scoreText, !$$0.isDiscrete, $$0.lightCoords, $$0.distanceToCameraSq, $$3);
         $$1.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);
      }

      if ($$0.nameTag != null) {
         $$2.submitNameTag($$1, $$0.nameTagAttachment, $$4, $$0.nameTag, !$$0.isDiscrete, $$0.lightCoords, $$0.distanceToCameraSq, $$3);
      }

      $$1.popPose();
   }

   public AvatarRenderState createRenderState() {
      return new AvatarRenderState();
   }

   public void extractRenderState(AvatarlikeEntity $$0, AvatarRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      HumanoidMobRenderer.extractHumanoidRenderState($$0, $$1, $$2, this.itemModelResolver);
      $$1.leftArmPose = getArmPose($$0, HumanoidArm.LEFT);
      $$1.rightArmPose = getArmPose($$0, HumanoidArm.RIGHT);
      $$1.skin = $$0.getSkin();
      $$1.arrowCount = $$0.getArrowCount();
      $$1.stingerCount = $$0.getStingerCount();
      $$1.isSpectator = $$0.isSpectator();
      $$1.showHat = $$0.isModelPartShown(PlayerModelPart.HAT);
      $$1.showJacket = $$0.isModelPartShown(PlayerModelPart.JACKET);
      $$1.showLeftPants = $$0.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
      $$1.showRightPants = $$0.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
      $$1.showLeftSleeve = $$0.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
      $$1.showRightSleeve = $$0.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
      $$1.showCape = $$0.isModelPartShown(PlayerModelPart.CAPE);
      this.extractFlightData($$0, $$1, $$2);
      this.extractCapeState($$0, $$1, $$2);
      if ($$1.distanceToCameraSq < 100.0) {
         $$1.scoreText = $$0.belowNameDisplay();
      } else {
         $$1.scoreText = null;
      }

      $$1.parrotOnLeftShoulder = $$0.getParrotVariantOnShoulder(true);
      $$1.parrotOnRightShoulder = $$0.getParrotVariantOnShoulder(false);
      $$1.id = $$0.getId();
      $$1.showExtraEars = $$0.showExtraEars();
      $$1.heldOnHead.clear();
      if ($$1.isUsingItem) {
         ItemStack $$3 = $$0.getItemInHand($$1.useItemHand);
         if ($$3.is(Items.SPYGLASS)) {
            this.itemModelResolver.updateForLiving($$1.heldOnHead, $$3, ItemDisplayContext.HEAD, $$0);
         }
      }
   }

   protected boolean shouldShowName(AvatarlikeEntity $$0, double $$1) {
      return super.shouldShowName($$0, $$1) && ($$0.shouldShowName() || $$0.hasCustomName() && $$0 == this.entityRenderDispatcher.crosshairPickEntity);
   }

   private void extractFlightData(AvatarlikeEntity $$0, AvatarRenderState $$1, float $$2) {
      $$1.fallFlyingTimeInTicks = (float)$$0.getFallFlyingTicks() + $$2;
      Vec3 $$3 = $$0.getViewVector($$2);
      Vec3 $$4 = $$0.avatarState().deltaMovementOnPreviousTick().lerp($$0.getDeltaMovement(), (double)$$2);
      if ($$4.horizontalDistanceSqr() > 1.0E-5F && $$3.horizontalDistanceSqr() > 1.0E-5F) {
         $$1.shouldApplyFlyingYRot = true;
         double $$5 = $$4.horizontal().normalize().dot($$3.horizontal().normalize());
         double $$6 = $$4.x * $$3.z - $$4.z * $$3.x;
         $$1.flyingYRot = (float)(Math.signum($$6) * Math.acos(Math.min(1.0, Math.abs($$5))));
      } else {
         $$1.shouldApplyFlyingYRot = false;
         $$1.flyingYRot = 0.0F;
      }
   }

   private void extractCapeState(AvatarlikeEntity $$0, AvatarRenderState $$1, float $$2) {
      ClientAvatarState $$3 = $$0.avatarState();
      double $$4 = $$3.getInterpolatedCloakX($$2) - Mth.lerp((double)$$2, $$0.xo, $$0.getX());
      double $$5 = $$3.getInterpolatedCloakY($$2) - Mth.lerp((double)$$2, $$0.yo, $$0.getY());
      double $$6 = $$3.getInterpolatedCloakZ($$2) - Mth.lerp((double)$$2, $$0.zo, $$0.getZ());
      float $$7 = Mth.rotLerp($$2, $$0.yBodyRotO, $$0.yBodyRot);
      double $$8 = (double)Mth.sin($$7 * (float) (Math.PI / 180.0));
      double $$9 = (double)(-Mth.cos($$7 * (float) (Math.PI / 180.0)));
      $$1.capeFlap = (float)$$5 * 10.0F;
      $$1.capeFlap = Mth.clamp($$1.capeFlap, -6.0F, 32.0F);
      $$1.capeLean = (float)($$4 * $$8 + $$6 * $$9) * 100.0F;
      $$1.capeLean *= 1.0F - $$1.fallFlyingScale();
      $$1.capeLean = Mth.clamp($$1.capeLean, 0.0F, 150.0F);
      $$1.capeLean2 = (float)($$4 * $$9 - $$6 * $$8) * 100.0F;
      $$1.capeLean2 = Mth.clamp($$1.capeLean2, -20.0F, 20.0F);
      float $$10 = $$3.getInterpolatedBob($$2);
      float $$11 = $$3.getInterpolatedWalkDistance($$2);
      $$1.capeFlap += Mth.sin($$11 * 6.0F) * 32.0F * $$10;
   }

   public void renderRightHand(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ResourceLocation $$3, boolean $$4) {
      this.renderHand($$0, $$1, $$2, $$3, this.model.rightArm, $$4);
   }

   public void renderLeftHand(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ResourceLocation $$3, boolean $$4) {
      this.renderHand($$0, $$1, $$2, $$3, this.model.leftArm, $$4);
   }

   private void renderHand(PoseStack $$0, SubmitNodeCollector $$1, int $$2, ResourceLocation $$3, ModelPart $$4, boolean $$5) {
      PlayerModel $$6 = this.getModel();
      $$4.resetPose();
      $$4.visible = true;
      $$6.leftSleeve.visible = $$5;
      $$6.rightSleeve.visible = $$5;
      $$6.leftArm.zRot = -0.1F;
      $$6.rightArm.zRot = 0.1F;
      $$1.submitModelPart($$4, $$0, RenderType.entityTranslucent($$3), $$2, OverlayTexture.NO_OVERLAY, null);
   }

   protected void setupRotations(AvatarRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      float $$4 = $$0.swimAmount;
      float $$5 = $$0.xRot;
      if ($$0.isFallFlying) {
         super.setupRotations($$0, $$1, $$2, $$3);
         float $$6 = $$0.fallFlyingScale();
         if (!$$0.isAutoSpinAttack) {
            $$1.mulPose(Axis.XP.rotationDegrees($$6 * (-90.0F - $$5)));
         }

         if ($$0.shouldApplyFlyingYRot) {
            $$1.mulPose(Axis.YP.rotation($$0.flyingYRot));
         }
      } else if ($$4 > 0.0F) {
         super.setupRotations($$0, $$1, $$2, $$3);
         float $$7 = $$0.isInWater ? -90.0F - $$5 : -90.0F;
         float $$8 = Mth.lerp($$4, 0.0F, $$7);
         $$1.mulPose(Axis.XP.rotationDegrees($$8));
         if ($$0.isVisuallySwimming) {
            $$1.translate(0.0F, -1.0F, 0.3F);
         }
      } else {
         super.setupRotations($$0, $$1, $$2, $$3);
      }
   }

   public boolean isEntityUpsideDown(AvatarlikeEntity $$0) {
      if ($$0.isModelPartShown(PlayerModelPart.CAPE)) {
         return $$0 instanceof Player $$1 ? isPlayerUpsideDown($$1) : super.isEntityUpsideDown($$0);
      } else {
         return false;
      }
   }

   public static boolean isPlayerUpsideDown(Player $$0) {
      return isUpsideDownName($$0.getGameProfile().name());
   }
}
