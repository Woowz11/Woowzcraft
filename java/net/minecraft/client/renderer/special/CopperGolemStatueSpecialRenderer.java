package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.CopperGolemStatueModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemOxidationLevels;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import org.joml.Vector3f;

public class CopperGolemStatueSpecialRenderer implements NoDataSpecialModelRenderer {
   private final CopperGolemStatueModel model;
   private final ResourceLocation texture;
   static final Map<CopperGolemStatueBlock.Pose, ModelLayerLocation> MODELS = Map.of(
      CopperGolemStatueBlock.Pose.STANDING,
      ModelLayers.COPPER_GOLEM,
      CopperGolemStatueBlock.Pose.SITTING,
      ModelLayers.COPPER_GOLEM_SITTING,
      CopperGolemStatueBlock.Pose.STAR,
      ModelLayers.COPPER_GOLEM_STAR,
      CopperGolemStatueBlock.Pose.RUNNING,
      ModelLayers.COPPER_GOLEM_RUNNING
   );

   public CopperGolemStatueSpecialRenderer(CopperGolemStatueModel $$0, ResourceLocation $$1) {
      this.model = $$0;
      this.texture = $$1;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      this.positionModel($$1);
      $$2.submitModel(this.model, Direction.SOUTH, $$1, RenderType.entityCutoutNoCull(this.texture), $$3, $$4, -1, null, $$6, null);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      this.positionModel($$1);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   private void positionModel(PoseStack $$0) {
      $$0.translate(0.5F, 1.5F, 0.5F);
      $$0.scale(-1.0F, -1.0F, 1.0F);
   }

   public static record Unbaked(ResourceLocation texture, CopperGolemStatueBlock.Pose pose) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<CopperGolemStatueSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("texture").forGetter(CopperGolemStatueSpecialRenderer.Unbaked::texture),
                  CopperGolemStatueBlock.Pose.CODEC.fieldOf("pose").forGetter(CopperGolemStatueSpecialRenderer.Unbaked::pose)
               )
               .apply($$0, CopperGolemStatueSpecialRenderer.Unbaked::new)
      );

      public Unbaked(WeatheringCopper.WeatherState $$0, CopperGolemStatueBlock.Pose $$1) {
         this(CopperGolemOxidationLevels.getOxidationLevel($$0).texture(), $$1);
      }

      @Override
      public MapCodec<CopperGolemStatueSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         CopperGolemStatueModel $$1 = new CopperGolemStatueModel(
            $$0.entityModelSet().bakeLayer((ModelLayerLocation)CopperGolemStatueSpecialRenderer.MODELS.get(this.pose))
         );
         return new CopperGolemStatueSpecialRenderer($$1, this.texture);
      }
   }
}
