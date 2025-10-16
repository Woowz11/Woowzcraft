package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ItemPickupParticleGroup extends ParticleGroup<ItemPickupParticle> {
   public ItemPickupParticleGroup(ParticleEngine $$0) {
      super($$0);
   }

   @Override
   public ParticleGroupRenderState extractRenderState(Frustum $$0, Camera $$1, float $$2) {
      return new ItemPickupParticleGroup.State(
         this.particles.stream().map($$2x -> ItemPickupParticleGroup.ParticleInstance.fromParticle($$2x, $$1, $$2)).toList()
      );
   }

   static record ParticleInstance(EntityRenderState itemRenderState, double xOffset, double yOffset, double zOffset) {
      final EntityRenderState itemRenderState;
      final double xOffset;
      final double yOffset;
      final double zOffset;

      public static ItemPickupParticleGroup.ParticleInstance fromParticle(ItemPickupParticle $$0, Camera $$1, float $$2) {
         float $$3 = ((float)$$0.life + $$2) / 3.0F;
         $$3 *= $$3;
         double $$4 = Mth.lerp((double)$$2, $$0.targetXOld, $$0.targetX);
         double $$5 = Mth.lerp((double)$$2, $$0.targetYOld, $$0.targetY);
         double $$6 = Mth.lerp((double)$$2, $$0.targetZOld, $$0.targetZ);
         double $$7 = Mth.lerp((double)$$3, $$0.itemRenderState.x, $$4);
         double $$8 = Mth.lerp((double)$$3, $$0.itemRenderState.y, $$5);
         double $$9 = Mth.lerp((double)$$3, $$0.itemRenderState.z, $$6);
         Vec3 $$10 = $$1.getPosition();
         return new ItemPickupParticleGroup.ParticleInstance($$0.itemRenderState, $$7 - $$10.x(), $$8 - $$10.y(), $$9 - $$10.z());
      }
   }

   static record State(List<ItemPickupParticleGroup.ParticleInstance> instances) implements ParticleGroupRenderState {
      @Override
      public void submit(SubmitNodeCollector $$0, CameraRenderState $$1) {
         PoseStack $$2 = new PoseStack();
         EntityRenderDispatcher $$3 = Minecraft.getInstance().getEntityRenderDispatcher();

         for(ItemPickupParticleGroup.ParticleInstance $$4 : this.instances) {
            $$3.submit($$4.itemRenderState, $$1, $$4.xOffset, $$4.yOffset, $$4.zOffset, $$2, $$0);
         }
      }
   }
}
