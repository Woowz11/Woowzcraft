package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

public class ConduitSpecialRenderer implements NoDataSpecialModelRenderer {
   private final MaterialSet materials;
   private final ModelPart model;

   public ConduitSpecialRenderer(MaterialSet $$0, ModelPart $$1) {
      this.materials = $$0;
      this.model = $$1;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      $$1.pushPose();
      $$1.translate(0.5F, 0.5F, 0.5F);
      $$2.submitModelPart(
         this.model,
         $$1,
         ConduitRenderer.SHELL_TEXTURE.renderType(RenderType::entitySolid),
         $$3,
         $$4,
         this.materials.get(ConduitRenderer.SHELL_TEXTURE),
         false,
         false,
         -1,
         null,
         $$6
      );
      $$1.popPose();
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.translate(0.5F, 0.5F, 0.5F);
      this.model.getExtentsForGui($$1, $$0);
   }

   public static record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ConduitSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new ConduitSpecialRenderer.Unbaked());

      @Override
      public MapCodec<ConduitSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new ConduitSpecialRenderer($$0.materials(), $$0.entityModelSet().bakeLayer(ModelLayers.CONDUIT_SHELL));
      }
   }
}
