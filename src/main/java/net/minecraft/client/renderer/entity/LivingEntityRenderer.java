package net.minecraft.client.renderer.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Team;

public abstract class LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
   extends EntityRenderer<T, S>
   implements RenderLayerParent<S, M> {
   private static final float EYE_BED_OFFSET = 0.1F;
   protected M model;
   protected final ItemModelResolver itemModelResolver;
   protected final List<RenderLayer<S, M>> layers = Lists.<RenderLayer<S, M>>newArrayList();

   public LivingEntityRenderer(EntityRendererProvider.Context $$0, M $$1, float $$2) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
      this.model = $$1;
      this.shadowRadius = $$2;
   }

   protected final boolean addLayer(RenderLayer<S, M> $$0) {
      return this.layers.add($$0);
   }

   @Override
   public M getModel() {
      return this.model;
   }

   protected AABB getBoundingBoxForCulling(T $$0) {
      AABB $$1 = super.getBoundingBoxForCulling($$0);
      if ($$0.getItemBySlot(EquipmentSlot.HEAD).is(Items.DRAGON_HEAD)) {
         float $$2 = 0.5F;
         return $$1.inflate(0.5, 0.5, 0.5);
      } else {
         return $$1;
      }
   }

   public void submit(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      if ($$0.hasPose(Pose.SLEEPING)) {
         Direction $$4 = $$0.bedOrientation;
         if ($$4 != null) {
            float $$5 = $$0.eyeHeight - 0.1F;
            $$1.translate((float)(-$$4.getStepX()) * $$5, 0.0F, (float)(-$$4.getStepZ()) * $$5);
         }
      }

      float $$6 = $$0.scale;
      $$1.scale($$6, $$6, $$6);
      this.setupRotations($$0, $$1, $$0.bodyRot, $$6);
      $$1.scale(-1.0F, -1.0F, 1.0F);
      this.scale($$0, $$1);
      $$1.translate(0.0F, -1.501F, 0.0F);
      boolean $$7 = this.isBodyVisible($$0);
      boolean $$8 = !$$7 && !$$0.isInvisibleToPlayer;
      RenderType $$9 = this.getRenderType($$0, $$7, $$8, $$0.appearsGlowing());
      if ($$9 != null) {
         int $$10 = getOverlayCoords($$0, this.getWhiteOverlayProgress($$0));
         int $$11 = $$8 ? 654311423 : -1;
         int $$12 = ARGB.multiply($$11, this.getModelTint($$0));
         $$2.submitModel(this.model, $$0, $$1, $$9, $$0.lightCoords, $$10, $$12, null, $$0.outlineColor, null);
      }

      if (this.shouldRenderLayers($$0) && !this.layers.isEmpty()) {
         this.model.setupAnim($$0);

         for(RenderLayer<S, M> $$13 : this.layers) {
            $$13.submit($$1, $$2, $$0.lightCoords, $$0, $$0.yRot, $$0.xRot);
         }
      }

      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   protected boolean shouldRenderLayers(S $$0) {
      return true;
   }

   protected int getModelTint(S $$0) {
      return -1;
   }

   public abstract ResourceLocation getTextureLocation(S var1);

   @Nullable
   protected RenderType getRenderType(S $$0, boolean $$1, boolean $$2, boolean $$3) {
      ResourceLocation $$4 = this.getTextureLocation($$0);
      if ($$2) {
         return RenderType.itemEntityTranslucentCull($$4);
      } else if ($$1) {
         return this.model.renderType($$4);
      } else {
         return $$3 ? RenderType.outline($$4) : null;
      }
   }

   public static int getOverlayCoords(LivingEntityRenderState $$0, float $$1) {
      return OverlayTexture.pack(OverlayTexture.u($$1), OverlayTexture.v($$0.hasRedOverlay));
   }

   protected boolean isBodyVisible(S $$0) {
      return !$$0.isInvisible;
   }

   private static float sleepDirectionToRotation(Direction $$0) {
      switch($$0) {
         case SOUTH:
            return 90.0F;
         case WEST:
            return 0.0F;
         case NORTH:
            return 270.0F;
         case EAST:
            return 180.0F;
         default:
            return 0.0F;
      }
   }

   protected boolean isShaking(S $$0) {
      return $$0.isFullyFrozen;
   }

   protected void setupRotations(S $$0, PoseStack $$1, float $$2, float $$3) {
      if (this.isShaking($$0)) {
         $$2 += (float)(Math.cos((double)((float)Mth.floor($$0.ageInTicks) * 3.25F)) * Math.PI * 0.4F);
      }

      if (!$$0.hasPose(Pose.SLEEPING)) {
         $$1.mulPose(Axis.YP.rotationDegrees(180.0F - $$2));
      }

      if ($$0.deathTime > 0.0F) {
         float $$4 = ($$0.deathTime - 1.0F) / 20.0F * 1.6F;
         $$4 = Mth.sqrt($$4);
         if ($$4 > 1.0F) {
            $$4 = 1.0F;
         }

         $$1.mulPose(Axis.ZP.rotationDegrees($$4 * this.getFlipDegrees()));
      } else if ($$0.isAutoSpinAttack) {
         $$1.mulPose(Axis.XP.rotationDegrees(-90.0F - $$0.xRot));
         $$1.mulPose(Axis.YP.rotationDegrees($$0.ageInTicks * -75.0F));
      } else if ($$0.hasPose(Pose.SLEEPING)) {
         Direction $$5 = $$0.bedOrientation;
         float $$6 = $$5 != null ? sleepDirectionToRotation($$5) : $$2;
         $$1.mulPose(Axis.YP.rotationDegrees($$6));
         $$1.mulPose(Axis.ZP.rotationDegrees(this.getFlipDegrees()));
         $$1.mulPose(Axis.YP.rotationDegrees(270.0F));
      } else if ($$0.isUpsideDown) {
         $$1.translate(0.0F, ($$0.boundingBoxHeight + 0.1F) / $$3, 0.0F);
         $$1.mulPose(Axis.ZP.rotationDegrees(180.0F));
      }
   }

   protected float getFlipDegrees() {
      return 90.0F;
   }

   protected float getWhiteOverlayProgress(S $$0) {
      return 0.0F;
   }

   protected void scale(S $$0, PoseStack $$1) {
   }

   protected boolean shouldShowName(T $$0, double $$1) {
      if ($$0.isDiscrete()) {
         float $$2 = 32.0F;
         if ($$1 >= 1024.0) {
            return false;
         }
      }

      Minecraft $$3 = Minecraft.getInstance();
      LocalPlayer $$4 = $$3.player;
      boolean $$5 = !$$0.isInvisibleTo($$4);
      if ($$0 != $$4) {
         Team $$6 = $$0.getTeam();
         Team $$7 = $$4.getTeam();
         if ($$6 != null) {
            Team.Visibility $$8 = $$6.getNameTagVisibility();
            switch($$8) {
               case ALWAYS:
                  return $$5;
               case NEVER:
                  return false;
               case HIDE_FOR_OTHER_TEAMS:
                  return $$7 == null ? $$5 : $$6.isAlliedTo($$7) && ($$6.canSeeFriendlyInvisibles() || $$5);
               case HIDE_FOR_OWN_TEAM:
                  return $$7 == null ? $$5 : !$$6.isAlliedTo($$7) && $$5;
               default:
                  return true;
            }
         }
      }

      return Minecraft.renderNames() && $$0 != $$3.getCameraEntity() && $$5 && !$$0.isVehicle();
   }

   public boolean isEntityUpsideDown(T $$0) {
      Component $$1 = $$0.getCustomName();
      return $$1 != null && isUpsideDownName($$1.getString());
   }

   protected static boolean isUpsideDownName(String $$0) {
      return "Dinnerbone".equals($$0) || "Grumm".equals($$0);
   }

   protected float getShadowRadius(S $$0) {
      return super.getShadowRadius($$0) * $$0.scale;
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      float $$3 = Mth.rotLerp($$2, $$0.yHeadRotO, $$0.yHeadRot);
      $$1.bodyRot = solveBodyRot($$0, $$3, $$2);
      $$1.yRot = Mth.wrapDegrees($$3 - $$1.bodyRot);
      $$1.xRot = $$0.getXRot($$2);
      $$1.isUpsideDown = this.isEntityUpsideDown($$0);
      if ($$1.isUpsideDown) {
         $$1.xRot *= -1.0F;
         $$1.yRot *= -1.0F;
      }

      if (!$$0.isPassenger() && $$0.isAlive()) {
         $$1.walkAnimationPos = $$0.walkAnimation.position($$2);
         $$1.walkAnimationSpeed = $$0.walkAnimation.speed($$2);
      } else {
         $$1.walkAnimationPos = 0.0F;
         $$1.walkAnimationSpeed = 0.0F;
      }

      Entity $$8 = $$0.getVehicle();
      if ($$8 instanceof LivingEntity $$4) {
         $$1.wornHeadAnimationPos = $$4.walkAnimation.position($$2);
      } else {
         $$1.wornHeadAnimationPos = $$1.walkAnimationPos;
      }

      $$1.scale = $$0.getScale();
      $$1.ageScale = $$0.getAgeScale();
      $$1.pose = $$0.getPose();
      $$1.bedOrientation = $$0.getBedOrientation();
      if ($$1.bedOrientation != null) {
         $$1.eyeHeight = $$0.getEyeHeight(Pose.STANDING);
      }

      label48: {
         $$1.isFullyFrozen = $$0.isFullyFrozen();
         $$1.isBaby = $$0.isBaby();
         $$1.isInWater = $$0.isInWater();
         $$1.isAutoSpinAttack = $$0.isAutoSpinAttack();
         $$1.hasRedOverlay = $$0.hurtTime > 0 || $$0.deathTime > 0;
         ItemStack $$5 = $$0.getItemBySlot(EquipmentSlot.HEAD);
         Item var8 = $$5.getItem();
         if (var8 instanceof BlockItem $$6) {
            Block var12 = $$6.getBlock();
            if (var12 instanceof AbstractSkullBlock $$7) {
               $$1.wornHeadType = $$7.getType();
               $$1.wornHeadProfile = $$5.get(DataComponents.PROFILE);
               $$1.headItem.clear();
               break label48;
            }
         }

         $$1.wornHeadType = null;
         $$1.wornHeadProfile = null;
         if (!HumanoidArmorLayer.shouldRender($$5, EquipmentSlot.HEAD)) {
            this.itemModelResolver.updateForLiving($$1.headItem, $$5, ItemDisplayContext.HEAD, $$0);
         } else {
            $$1.headItem.clear();
         }
      }

      $$1.deathTime = $$0.deathTime > 0 ? (float)$$0.deathTime + $$2 : 0.0F;
      Minecraft $$8 = Minecraft.getInstance();
      $$1.isInvisibleToPlayer = $$1.isInvisible && $$0.isInvisibleTo($$8.player);
   }

   protected void extractAdditionalHitboxes(T $$0, Builder<HitboxRenderState> $$1, float $$2) {
      AABB $$3 = $$0.getBoundingBox();
      float $$4 = 0.01F;
      HitboxRenderState $$5 = new HitboxRenderState(
         $$3.minX - $$0.getX(),
         (double)($$0.getEyeHeight() - 0.01F),
         $$3.minZ - $$0.getZ(),
         $$3.maxX - $$0.getX(),
         (double)($$0.getEyeHeight() + 0.01F),
         $$3.maxZ - $$0.getZ(),
         1.0F,
         0.0F,
         0.0F
      );
      $$1.add($$5);
   }

   private static float solveBodyRot(LivingEntity $$0, float $$1, float $$2) {
      Entity $$4 = $$0.getVehicle();
      if ($$4 instanceof LivingEntity $$3) {
         float $$4x = Mth.rotLerp($$2, $$3.yBodyRotO, $$3.yBodyRot);
         float $$5 = 85.0F;
         float $$6 = Mth.clamp(Mth.wrapDegrees($$1 - $$4x), -85.0F, 85.0F);
         float var8 = $$1 - $$6;
         if (Math.abs($$6) > 50.0F) {
            var8 += $$6 * 0.2F;
         }

         return var8;
      } else {
         return Mth.rotLerp($$2, $$0.yBodyRotO, $$0.yBodyRot);
      }
   }
}
