package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class BeaconRenderer<T extends BlockEntity & BeaconBeamOwner> implements BlockEntityRenderer<T, BeaconRenderState> {
   public static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");
   public static final int MAX_RENDER_Y = 2048;
   private static final float BEAM_SCALE_THRESHOLD = 96.0F;
   public static final float SOLID_BEAM_RADIUS = 0.2F;
   public static final float BEAM_GLOW_RADIUS = 0.25F;

   public BeaconRenderState createRenderState() {
      return new BeaconRenderState();
   }

   public void extractRenderState(T $$0, BeaconRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      extract($$0, $$1, $$2, $$3);
   }

   public static <T extends BlockEntity & BeaconBeamOwner> void extract(T $$0, BeaconRenderState $$1, float $$2, Vec3 $$3) {
      $$1.animationTime = $$0.getLevel() != null ? (float)Math.floorMod($$0.getLevel().getGameTime(), 40) + $$2 : 0.0F;
      $$1.sections = $$0.getBeamSections().stream().map($$0x -> new BeaconRenderState.Section($$0x.getColor(), $$0x.getHeight())).toList();
      float $$4 = (float)$$3.subtract($$1.blockPos.getCenter()).horizontalDistance();
      LocalPlayer $$5 = Minecraft.getInstance().player;
      $$1.beamRadiusScale = $$5 != null && $$5.isScoping() ? 1.0F : Math.max(1.0F, $$4 / 96.0F);
   }

   public void submit(BeaconRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      int $$4 = 0;

      for(int $$5 = 0; $$5 < $$0.sections.size(); ++$$5) {
         BeaconRenderState.Section $$6 = (BeaconRenderState.Section)$$0.sections.get($$5);
         submitBeaconBeam($$1, $$2, $$0.beamRadiusScale, $$0.animationTime, $$4, $$5 == $$0.sections.size() - 1 ? 2048 : $$6.height(), $$6.color());
         $$4 += $$6.height();
      }
   }

   private static void submitBeaconBeam(PoseStack $$0, SubmitNodeCollector $$1, float $$2, float $$3, int $$4, int $$5, int $$6) {
      submitBeaconBeam($$0, $$1, BEAM_LOCATION, 1.0F, $$3, $$4, $$5, $$6, 0.2F * $$2, 0.25F * $$2);
   }

   public static void submitBeaconBeam(
      PoseStack $$0, SubmitNodeCollector $$1, ResourceLocation $$2, float $$3, float $$4, int $$5, int $$6, int $$7, float $$8, float $$9
   ) {
      int $$10 = $$5 + $$6;
      $$0.pushPose();
      $$0.translate(0.5, 0.0, 0.5);
      float $$11 = $$6 < 0 ? $$4 : -$$4;
      float $$12 = Mth.frac($$11 * 0.2F - (float)Mth.floor($$11 * 0.1F));
      $$0.pushPose();
      $$0.mulPose(Axis.YP.rotationDegrees($$4 * 2.25F - 45.0F));
      float $$13 = 0.0F;
      float $$16 = 0.0F;
      float $$17 = -$$8;
      float $$18 = 0.0F;
      float $$19 = 0.0F;
      float $$20 = -$$8;
      float $$21 = 0.0F;
      float $$22 = 1.0F;
      float $$23 = -1.0F + $$12;
      float $$24 = (float)$$6 * $$3 * (0.5F / $$8) + $$23;
      $$1.submitCustomGeometry(
         $$0,
         RenderType.beaconBeam($$2, false),
         ($$9x, $$10x) -> renderPart($$9x, $$10x, $$7, $$5, $$10, 0.0F, $$8, $$8, 0.0F, $$17, 0.0F, 0.0F, $$20, 0.0F, 1.0F, $$24, $$23)
      );
      $$0.popPose();
      $$13 = -$$9;
      float $$26 = -$$9;
      $$16 = -$$9;
      $$17 = -$$9;
      $$21 = 0.0F;
      $$22 = 1.0F;
      $$23 = -1.0F + $$12;
      $$24 = (float)$$6 * $$3 + $$23;
      $$1.submitCustomGeometry(
         $$0,
         RenderType.beaconBeam($$2, true),
         ($$13, $$14) -> renderPart($$13, $$14, ARGB.color(32, $$7), $$5, $$10, $$13, $$26, $$9, $$16, $$17, $$9, $$9, $$9, 0.0F, 1.0F, $$24, $$23)
      );
      $$0.popPose();
   }

   private static void renderPart(
      PoseStack.Pose $$0,
      VertexConsumer $$1,
      int $$2,
      int $$3,
      int $$4,
      float $$5,
      float $$6,
      float $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11,
      float $$12,
      float $$13,
      float $$14,
      float $$15,
      float $$16
   ) {
      renderQuad($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$13, $$14, $$15, $$16);
      renderQuad($$0, $$1, $$2, $$3, $$4, $$11, $$12, $$9, $$10, $$13, $$14, $$15, $$16);
      renderQuad($$0, $$1, $$2, $$3, $$4, $$7, $$8, $$11, $$12, $$13, $$14, $$15, $$16);
      renderQuad($$0, $$1, $$2, $$3, $$4, $$9, $$10, $$5, $$6, $$13, $$14, $$15, $$16);
   }

   private static void renderQuad(
      PoseStack.Pose $$0,
      VertexConsumer $$1,
      int $$2,
      int $$3,
      int $$4,
      float $$5,
      float $$6,
      float $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11,
      float $$12
   ) {
      addVertex($$0, $$1, $$2, $$4, $$5, $$6, $$10, $$11);
      addVertex($$0, $$1, $$2, $$3, $$5, $$6, $$10, $$12);
      addVertex($$0, $$1, $$2, $$3, $$7, $$8, $$9, $$12);
      addVertex($$0, $$1, $$2, $$4, $$7, $$8, $$9, $$11);
   }

   private static void addVertex(PoseStack.Pose $$0, VertexConsumer $$1, int $$2, int $$3, float $$4, float $$5, float $$6, float $$7) {
      $$1.addVertex($$0, $$4, (float)$$3, $$5)
         .setColor($$2)
         .setUv($$6, $$7)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal($$0, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   @Override
   public int getViewDistance() {
      return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
   }

   @Override
   public boolean shouldRender(T $$0, Vec3 $$1) {
      return Vec3.atCenterOf($$0.getBlockPos()).multiply(1.0, 0.0, 1.0).closerThan($$1.multiply(1.0, 0.0, 1.0), (double)this.getViewDistance());
   }
}
