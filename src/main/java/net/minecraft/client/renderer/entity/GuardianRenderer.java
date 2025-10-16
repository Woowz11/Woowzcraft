package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GuardianRenderer extends MobRenderer<Guardian, GuardianRenderState, GuardianModel> {
   private static final ResourceLocation GUARDIAN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian.png");
   private static final ResourceLocation GUARDIAN_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian_beam.png");
   private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_LOCATION);

   public GuardianRenderer(EntityRendererProvider.Context $$0) {
      this($$0, 0.5F, ModelLayers.GUARDIAN);
   }

   protected GuardianRenderer(EntityRendererProvider.Context $$0, float $$1, ModelLayerLocation $$2) {
      super($$0, new GuardianModel($$0.bakeLayer($$2)), $$1);
   }

   public boolean shouldRender(Guardian $$0, Frustum $$1, double $$2, double $$3, double $$4) {
      if (super.shouldRender($$0, $$1, $$2, $$3, $$4)) {
         return true;
      } else {
         if ($$0.hasActiveAttackTarget()) {
            LivingEntity $$5 = $$0.getActiveAttackTarget();
            if ($$5 != null) {
               Vec3 $$6 = this.getPosition($$5, (double)$$5.getBbHeight() * 0.5, 1.0F);
               Vec3 $$7 = this.getPosition($$0, (double)$$0.getEyeHeight(), 1.0F);
               return $$1.isVisible(new AABB($$7.x, $$7.y, $$7.z, $$6.x, $$6.y, $$6.z));
            }
         }

         return false;
      }
   }

   private Vec3 getPosition(LivingEntity $$0, double $$1, float $$2) {
      double $$3 = Mth.lerp((double)$$2, $$0.xOld, $$0.getX());
      double $$4 = Mth.lerp((double)$$2, $$0.yOld, $$0.getY()) + $$1;
      double $$5 = Mth.lerp((double)$$2, $$0.zOld, $$0.getZ());
      return new Vec3($$3, $$4, $$5);
   }

   public void submit(GuardianRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      super.submit($$0, $$1, $$2, $$3);
      Vec3 $$4 = $$0.attackTargetPosition;
      if ($$4 != null) {
         float $$5 = $$0.attackTime * 0.5F % 1.0F;
         $$1.pushPose();
         $$1.translate(0.0F, $$0.eyeHeight, 0.0F);
         renderBeam($$1, $$2, $$4.subtract($$0.eyePosition), $$0.attackTime, $$0.attackScale, $$5);
         $$1.popPose();
      }
   }

   private static void renderBeam(PoseStack $$0, SubmitNodeCollector $$1, Vec3 $$2, float $$3, float $$4, float $$5) {
      float $$6 = (float)($$2.length() + 1.0);
      $$2 = $$2.normalize();
      float $$7 = (float)Math.acos($$2.y);
      float $$8 = (float) (Math.PI / 2) - (float)Math.atan2($$2.z, $$2.x);
      $$0.mulPose(Axis.YP.rotationDegrees($$8 * (180.0F / (float)Math.PI)));
      $$0.mulPose(Axis.XP.rotationDegrees($$7 * (180.0F / (float)Math.PI)));
      float $$9 = $$3 * 0.05F * -1.5F;
      float $$10 = $$4 * $$4;
      int $$11 = 64 + (int)($$10 * 191.0F);
      int $$12 = 32 + (int)($$10 * 191.0F);
      int $$13 = 128 - (int)($$10 * 64.0F);
      float $$14 = 0.2F;
      float $$15 = 0.282F;
      float $$16 = Mth.cos($$9 + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
      float $$17 = Mth.sin($$9 + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
      float $$18 = Mth.cos($$9 + (float) (Math.PI / 4)) * 0.282F;
      float $$19 = Mth.sin($$9 + (float) (Math.PI / 4)) * 0.282F;
      float $$20 = Mth.cos($$9 + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
      float $$21 = Mth.sin($$9 + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
      float $$22 = Mth.cos($$9 + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
      float $$23 = Mth.sin($$9 + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
      float $$24 = Mth.cos($$9 + (float) Math.PI) * 0.2F;
      float $$25 = Mth.sin($$9 + (float) Math.PI) * 0.2F;
      float $$26 = Mth.cos($$9 + 0.0F) * 0.2F;
      float $$27 = Mth.sin($$9 + 0.0F) * 0.2F;
      float $$28 = Mth.cos($$9 + (float) (Math.PI / 2)) * 0.2F;
      float $$29 = Mth.sin($$9 + (float) (Math.PI / 2)) * 0.2F;
      float $$30 = Mth.cos($$9 + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
      float $$31 = Mth.sin($$9 + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
      float $$33 = 0.0F;
      float $$34 = 0.4999F;
      float $$35 = -1.0F + $$5;
      float $$36 = $$35 + $$6 * 2.5F;
      $$1.submitCustomGeometry($$0, BEAM_RENDER_TYPE, ($$23x, $$24x) -> {
         vertex($$24x, $$23x, $$24, $$6, $$25, $$11, $$12, $$13, 0.4999F, $$36);
         vertex($$24x, $$23x, $$24, 0.0F, $$25, $$11, $$12, $$13, 0.4999F, $$35);
         vertex($$24x, $$23x, $$26, 0.0F, $$27, $$11, $$12, $$13, 0.0F, $$35);
         vertex($$24x, $$23x, $$26, $$6, $$27, $$11, $$12, $$13, 0.0F, $$36);
         vertex($$24x, $$23x, $$28, $$6, $$29, $$11, $$12, $$13, 0.4999F, $$36);
         vertex($$24x, $$23x, $$28, 0.0F, $$29, $$11, $$12, $$13, 0.4999F, $$35);
         vertex($$24x, $$23x, $$30, 0.0F, $$31, $$11, $$12, $$13, 0.0F, $$35);
         vertex($$24x, $$23x, $$30, $$6, $$31, $$11, $$12, $$13, 0.0F, $$36);
         float $$25xx = Mth.floor($$3) % 2 == 0 ? 0.5F : 0.0F;
         vertex($$24x, $$23x, $$16, $$6, $$17, $$11, $$12, $$13, 0.5F, $$25xx + 0.5F);
         vertex($$24x, $$23x, $$18, $$6, $$19, $$11, $$12, $$13, 1.0F, $$25xx + 0.5F);
         vertex($$24x, $$23x, $$22, $$6, $$23, $$11, $$12, $$13, 1.0F, $$25xx);
         vertex($$24x, $$23x, $$20, $$6, $$21, $$11, $$12, $$13, 0.5F, $$25xx);
      });
   }

   private static void vertex(VertexConsumer $$0, PoseStack.Pose $$1, float $$2, float $$3, float $$4, int $$5, int $$6, int $$7, float $$8, float $$9) {
      $$0.addVertex($$1, $$2, $$3, $$4)
         .setColor($$5, $$6, $$7, 255)
         .setUv($$8, $$9)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal($$1, 0.0F, 1.0F, 0.0F);
   }

   public ResourceLocation getTextureLocation(GuardianRenderState $$0) {
      return GUARDIAN_LOCATION;
   }

   public GuardianRenderState createRenderState() {
      return new GuardianRenderState();
   }

   public void extractRenderState(Guardian $$0, GuardianRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.spikesAnimation = $$0.getSpikesAnimation($$2);
      $$1.tailAnimation = $$0.getTailAnimation($$2);
      $$1.eyePosition = $$0.getEyePosition($$2);
      Entity $$3 = getEntityToLookAt($$0);
      if ($$3 != null) {
         $$1.lookDirection = $$0.getViewVector($$2);
         $$1.lookAtPosition = $$3.getEyePosition($$2);
      } else {
         $$1.lookDirection = null;
         $$1.lookAtPosition = null;
      }

      LivingEntity $$4 = $$0.getActiveAttackTarget();
      if ($$4 != null) {
         $$1.attackScale = $$0.getAttackAnimationScale($$2);
         $$1.attackTime = $$0.getClientSideAttackTime() + $$2;
         $$1.attackTargetPosition = this.getPosition($$4, (double)$$4.getBbHeight() * 0.5, $$2);
      } else {
         $$1.attackTargetPosition = null;
      }
   }

   @Nullable
   private static Entity getEntityToLookAt(Guardian $$0) {
      Entity $$1 = Minecraft.getInstance().getCameraEntity();
      return (Entity)($$0.hasActiveAttackTarget() ? $$0.getActiveAttackTarget() : $$1);
   }
}
