package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public interface BlockEntityRenderer<T extends BlockEntity, S extends BlockEntityRenderState> {
   S createRenderState();

   default void extractRenderState(T $$0, S $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderState.extractBase($$0, $$1, $$4);
   }

   void submit(S var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4);

   default boolean shouldRenderOffScreen() {
      return false;
   }

   default int getViewDistance() {
      return 64;
   }

   default boolean shouldRender(T $$0, Vec3 $$1) {
      return Vec3.atCenterOf($$0.getBlockPos()).closerThan($$1, (double)this.getViewDistance());
   }
}
