package net.minecraft.client.renderer.state;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;

public record BlockOutlineRenderState(
   BlockPos pos,
   boolean isTranslucent,
   boolean highContrast,
   VoxelShape shape,
   @Nullable VoxelShape collisionShape,
   @Nullable VoxelShape occlusionShape,
   @Nullable VoxelShape interactionShape
) {
   public BlockOutlineRenderState(BlockPos $$0, boolean $$1, boolean $$2, VoxelShape $$3) {
      this($$0, $$1, $$2, $$3, null, null, null);
   }
}
