package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

public class TridentSpecialRenderer implements NoDataSpecialModelRenderer {
   private final TridentModel model;

   public TridentSpecialRenderer(TridentModel $$0) {
      this.model = $$0;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      $$1.pushPose();
      $$1.scale(1.0F, -1.0F, -1.0F);
      $$2.submitModelPart(this.model.root(), $$1, this.model.renderType(TridentModel.TEXTURE), $$3, $$4, null, false, $$5, -1, null, $$6);
      $$1.popPose();
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.scale(1.0F, -1.0F, -1.0F);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   public static record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<TridentSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new TridentSpecialRenderer.Unbaked());

      @Override
      public MapCodec<TridentSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new TridentSpecialRenderer(new TridentModel($$0.entityModelSet().bakeLayer(ModelLayers.TRIDENT)));
      }
   }
}
