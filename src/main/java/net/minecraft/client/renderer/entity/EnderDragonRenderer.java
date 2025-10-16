package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.dragon.EnderDragonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EnderDragonRenderer extends EntityRenderer<EnderDragon, EnderDragonRenderState> {
   public static final ResourceLocation CRYSTAL_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal_beam.png");
   private static final ResourceLocation DRAGON_EXPLODING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
   private static final ResourceLocation DRAGON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
   private static final ResourceLocation DRAGON_EYES_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(DRAGON_LOCATION);
   private static final RenderType DECAL = RenderType.entityDecal(DRAGON_LOCATION);
   private static final RenderType EYES = RenderType.eyes(DRAGON_EYES_LOCATION);
   private static final RenderType BEAM = RenderType.entitySmoothCutout(CRYSTAL_BEAM_LOCATION);
   private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0) / 2.0);
   private final EnderDragonModel model;

   public EnderDragonRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.shadowRadius = 0.5F;
      this.model = new EnderDragonModel($$0.bakeLayer(ModelLayers.ENDER_DRAGON));
   }

   public void submit(EnderDragonRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      float $$4 = $$0.getHistoricalPos(7).yRot();
      float $$5 = (float)($$0.getHistoricalPos(5).y() - $$0.getHistoricalPos(10).y());
      $$1.mulPose(Axis.YP.rotationDegrees(-$$4));
      $$1.mulPose(Axis.XP.rotationDegrees($$5 * 10.0F));
      $$1.translate(0.0F, 0.0F, 1.0F);
      $$1.scale(-1.0F, -1.0F, 1.0F);
      $$1.translate(0.0F, -1.501F, 0.0F);
      int $$6 = OverlayTexture.pack(0.0F, $$0.hasRedOverlay);
      if ($$0.deathTime > 0.0F) {
         int $$7 = ARGB.white($$0.deathTime / 200.0F);
         $$2.order(0)
            .submitModel(
               this.model,
               $$0,
               $$1,
               RenderType.dragonExplosionAlpha(DRAGON_EXPLODING_LOCATION),
               $$0.lightCoords,
               OverlayTexture.NO_OVERLAY,
               $$7,
               null,
               $$0.outlineColor,
               null
            );
         $$2.order(1).submitModel(this.model, $$0, $$1, DECAL, $$0.lightCoords, $$6, -1, null, $$0.outlineColor, null);
      } else {
         $$2.order(0).submitModel(this.model, $$0, $$1, RENDER_TYPE, $$0.lightCoords, $$6, -1, null, $$0.outlineColor, null);
      }

      $$2.submitModel(this.model, $$0, $$1, EYES, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null);
      if ($$0.deathTime > 0.0F) {
         float $$8 = $$0.deathTime / 200.0F;
         $$1.pushPose();
         $$1.translate(0.0F, -1.0F, -2.0F);
         submitRays($$1, $$8, $$2, RenderType.dragonRays());
         submitRays($$1, $$8, $$2, RenderType.dragonRaysDepth());
         $$1.popPose();
      }

      $$1.popPose();
      if ($$0.beamOffset != null) {
         submitCrystalBeams((float)$$0.beamOffset.x, (float)$$0.beamOffset.y, (float)$$0.beamOffset.z, $$0.ageInTicks, $$1, $$2, $$0.lightCoords);
      }

      super.submit($$0, $$1, $$2, $$3);
   }

   private static void submitRays(PoseStack $$0, float $$1, SubmitNodeCollector $$2, RenderType $$3) {
      $$2.submitCustomGeometry(
         $$0,
         $$3,
         ($$1x, $$2x) -> {
            float $$3xx = Math.min($$1 > 0.8F ? ($$1 - 0.8F) / 0.2F : 0.0F, 1.0F);
            int $$4 = ARGB.colorFromFloat(1.0F - $$3xx, 1.0F, 1.0F, 1.0F);
            int $$5 = 16711935;
            RandomSource $$6 = RandomSource.create(432L);
            Vector3f $$7 = new Vector3f();
            Vector3f $$8 = new Vector3f();
            Vector3f $$9 = new Vector3f();
            Vector3f $$10 = new Vector3f();
            Quaternionf $$11 = new Quaternionf();
            int $$12 = Mth.floor(($$1 + $$1 * $$1) / 2.0F * 60.0F);
   
            for(int $$13 = 0; $$13 < $$12; ++$$13) {
               $$11.rotationXYZ($$6.nextFloat() * (float) (Math.PI * 2), $$6.nextFloat() * (float) (Math.PI * 2), $$6.nextFloat() * (float) (Math.PI * 2))
                  .rotateXYZ(
                     $$6.nextFloat() * (float) (Math.PI * 2),
                     $$6.nextFloat() * (float) (Math.PI * 2),
                     $$6.nextFloat() * (float) (Math.PI * 2) + $$1 * (float) (Math.PI / 2)
                  );
               $$1x.rotate($$11);
               float $$14 = $$6.nextFloat() * 20.0F + 5.0F + $$3xx * 10.0F;
               float $$15 = $$6.nextFloat() * 2.0F + 1.0F + $$3xx * 2.0F;
               $$8.set(-HALF_SQRT_3 * $$15, $$14, -0.5F * $$15);
               $$9.set(HALF_SQRT_3 * $$15, $$14, -0.5F * $$15);
               $$10.set(0.0F, $$14, $$15);
               $$2x.addVertex($$1x, $$7).setColor($$4);
               $$2x.addVertex($$1x, $$8).setColor(16711935);
               $$2x.addVertex($$1x, $$9).setColor(16711935);
               $$2x.addVertex($$1x, $$7).setColor($$4);
               $$2x.addVertex($$1x, $$9).setColor(16711935);
               $$2x.addVertex($$1x, $$10).setColor(16711935);
               $$2x.addVertex($$1x, $$7).setColor($$4);
               $$2x.addVertex($$1x, $$10).setColor(16711935);
               $$2x.addVertex($$1x, $$8).setColor(16711935);
            }
         }
      );
   }

   public static void submitCrystalBeams(float $$0, float $$1, float $$2, float $$3, PoseStack $$4, SubmitNodeCollector $$5, int $$6) {
      float $$7 = Mth.sqrt($$0 * $$0 + $$2 * $$2);
      float $$8 = Mth.sqrt($$0 * $$0 + $$1 * $$1 + $$2 * $$2);
      $$4.pushPose();
      $$4.translate(0.0F, 2.0F, 0.0F);
      $$4.mulPose(Axis.YP.rotation((float)(-Math.atan2((double)$$2, (double)$$0)) - (float) (Math.PI / 2)));
      $$4.mulPose(Axis.XP.rotation((float)(-Math.atan2((double)$$7, (double)$$1)) - (float) (Math.PI / 2)));
      float $$9 = 0.0F - $$3 * 0.01F;
      float $$10 = $$8 / 32.0F - $$3 * 0.01F;
      $$5.submitCustomGeometry(
         $$4,
         BEAM,
         ($$4x, $$5x) -> {
            int $$6xx = 8;
            float $$7xx = 0.0F;
            float $$8xx = 0.75F;
            float $$9xx = 0.0F;
   
            for(int $$10xx = 1; $$10xx <= 8; ++$$10xx) {
               float $$11 = Mth.sin((float)$$10xx * (float) (Math.PI * 2) / 8.0F) * 0.75F;
               float $$12 = Mth.cos((float)$$10xx * (float) (Math.PI * 2) / 8.0F) * 0.75F;
               float $$13 = (float)$$10xx / 8.0F;
               $$5x.addVertex($$4x, $$7xx * 0.2F, $$8xx * 0.2F, 0.0F)
                  .setColor(-16777216)
                  .setUv($$9xx, $$9)
                  .setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight($$6)
                  .setNormal($$4x, 0.0F, -1.0F, 0.0F);
               $$5x.addVertex($$4x, $$7xx, $$8xx, $$8)
                  .setColor(-1)
                  .setUv($$9xx, $$10)
                  .setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight($$6)
                  .setNormal($$4x, 0.0F, -1.0F, 0.0F);
               $$5x.addVertex($$4x, $$11, $$12, $$8)
                  .setColor(-1)
                  .setUv($$13, $$10)
                  .setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight($$6)
                  .setNormal($$4x, 0.0F, -1.0F, 0.0F);
               $$5x.addVertex($$4x, $$11 * 0.2F, $$12 * 0.2F, 0.0F)
                  .setColor(-16777216)
                  .setUv($$13, $$9)
                  .setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight($$6)
                  .setNormal($$4x, 0.0F, -1.0F, 0.0F);
               $$7xx = $$11;
               $$8xx = $$12;
               $$9xx = $$13;
            }
         }
      );
      $$4.popPose();
   }

   public EnderDragonRenderState createRenderState() {
      return new EnderDragonRenderState();
   }

   public void extractRenderState(EnderDragon $$0, EnderDragonRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.flapTime = Mth.lerp($$2, $$0.oFlapTime, $$0.flapTime);
      $$1.deathTime = $$0.dragonDeathTime > 0 ? (float)$$0.dragonDeathTime + $$2 : 0.0F;
      $$1.hasRedOverlay = $$0.hurtTime > 0;
      EndCrystal $$3 = $$0.nearestCrystal;
      if ($$3 != null) {
         Vec3 $$4 = $$3.getPosition($$2).add(0.0, (double)EndCrystalRenderer.getY((float)$$3.time + $$2), 0.0);
         $$1.beamOffset = $$4.subtract($$0.getPosition($$2));
      } else {
         $$1.beamOffset = null;
      }

      DragonPhaseInstance $$5 = $$0.getPhaseManager().getCurrentPhase();
      $$1.isLandingOrTakingOff = $$5 == EnderDragonPhase.LANDING || $$5 == EnderDragonPhase.TAKEOFF;
      $$1.isSitting = $$5.isSitting();
      BlockPos $$6 = $$0.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation($$0.getFightOrigin()));
      $$1.distanceToEgg = $$6.distToCenterSqr($$0.position());
      $$1.partialTicks = $$0.isDeadOrDying() ? 0.0F : $$2;
      $$1.flightHistory.copyFrom($$0.flightHistory);
   }

   protected void extractAdditionalHitboxes(EnderDragon $$0, Builder<HitboxRenderState> $$1, float $$2) {
      super.extractAdditionalHitboxes($$0, $$1, $$2);
      double $$3 = -Mth.lerp((double)$$2, $$0.xOld, $$0.getX());
      double $$4 = -Mth.lerp((double)$$2, $$0.yOld, $$0.getY());
      double $$5 = -Mth.lerp((double)$$2, $$0.zOld, $$0.getZ());

      for(EnderDragonPart $$6 : $$0.getSubEntities()) {
         AABB $$7 = $$6.getBoundingBox();
         HitboxRenderState $$8 = new HitboxRenderState(
            $$7.minX - $$6.getX(),
            $$7.minY - $$6.getY(),
            $$7.minZ - $$6.getZ(),
            $$7.maxX - $$6.getX(),
            $$7.maxY - $$6.getY(),
            $$7.maxZ - $$6.getZ(),
            (float)($$3 + Mth.lerp((double)$$2, $$6.xOld, $$6.getX())),
            (float)($$4 + Mth.lerp((double)$$2, $$6.yOld, $$6.getY())),
            (float)($$5 + Mth.lerp((double)$$2, $$6.zOld, $$6.getZ())),
            0.25F,
            1.0F,
            0.0F
         );
         $$1.add($$8);
      }
   }

   protected boolean affectedByCulling(EnderDragon $$0) {
      return false;
   }
}
