package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;

public class ElderGuardianParticleGroup extends ParticleGroup<ElderGuardianParticle> {
   public ElderGuardianParticleGroup(ParticleEngine $$0) {
      super($$0);
   }

   @Override
   public ParticleGroupRenderState extractRenderState(Frustum $$0, Camera $$1, float $$2) {
      return new ElderGuardianParticleGroup.State(
         this.particles.stream().map($$2x -> ElderGuardianParticleGroup.ElderGuardianParticleRenderState.fromParticle($$2x, $$1, $$2)).toList()
      );
   }

   static record ElderGuardianParticleRenderState(Model<Unit> model, PoseStack poseStack, RenderType renderType, int color) {
      final Model<Unit> model;
      final PoseStack poseStack;
      final RenderType renderType;
      final int color;

      public static ElderGuardianParticleGroup.ElderGuardianParticleRenderState fromParticle(ElderGuardianParticle $$0, Camera $$1, float $$2) {
         float $$3 = ((float)$$0.age + $$2) / (float)$$0.lifetime;
         float $$4 = 0.05F + 0.5F * Mth.sin($$3 * (float) Math.PI);
         int $$5 = ARGB.colorFromFloat($$4, 1.0F, 1.0F, 1.0F);
         PoseStack $$6 = new PoseStack();
         $$6.pushPose();
         $$6.mulPose($$1.rotation());
         $$6.mulPose(Axis.XP.rotationDegrees(60.0F - 150.0F * $$3));
         float $$7 = 0.42553192F;
         $$6.scale(0.42553192F, -0.42553192F, -0.42553192F);
         $$6.translate(0.0F, -0.56F, 3.5F);
         return new ElderGuardianParticleGroup.ElderGuardianParticleRenderState($$0.model, $$6, $$0.renderType, $$5);
      }
   }

   static record State(List<ElderGuardianParticleGroup.ElderGuardianParticleRenderState> states) implements ParticleGroupRenderState {
      @Override
      public void submit(SubmitNodeCollector $$0, CameraRenderState $$1) {
         for(ElderGuardianParticleGroup.ElderGuardianParticleRenderState $$2 : this.states) {
            $$0.submitModel($$2.model, Unit.INSTANCE, $$2.poseStack, $$2.renderType, 15728880, OverlayTexture.NO_OVERLAY, $$2.color, null, 0, null);
         }
      }
   }
}
