package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Set;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

public class ChestSpecialRenderer implements NoDataSpecialModelRenderer {
   public static final ResourceLocation GIFT_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("christmas");
   public static final ResourceLocation NORMAL_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("normal");
   public static final ResourceLocation TRAPPED_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("trapped");
   public static final ResourceLocation ENDER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("ender");
   public static final ResourceLocation COPPER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("copper");
   public static final ResourceLocation EXPOSED_COPPER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("copper_exposed");
   public static final ResourceLocation WEATHERED_COPPER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("copper_weathered");
   public static final ResourceLocation OXIDIZED_COPPER_CHEST_TEXTURE = ResourceLocation.withDefaultNamespace("copper_oxidized");
   private final MaterialSet materials;
   private final ChestModel model;
   private final Material material;
   private final float openness;

   public ChestSpecialRenderer(MaterialSet $$0, ChestModel $$1, Material $$2, float $$3) {
      this.materials = $$0;
      this.model = $$1;
      this.material = $$2;
      this.openness = $$3;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      $$2.submitModel(
         this.model,
         Float.valueOf(this.openness),
         $$1,
         this.material.renderType(RenderType::entitySolid),
         $$3,
         $$4,
         -1,
         this.materials.get(this.material),
         $$6,
         null
      );
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      this.model.setupAnim(this.openness);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   public static record Unbaked(ResourceLocation texture, float openness) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ChestSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("texture").forGetter(ChestSpecialRenderer.Unbaked::texture),
                  Codec.FLOAT.optionalFieldOf("openness", Float.valueOf(0.0F)).forGetter(ChestSpecialRenderer.Unbaked::openness)
               )
               .apply($$0, ChestSpecialRenderer.Unbaked::new)
      );

      public Unbaked(ResourceLocation $$0) {
         this($$0, 0.0F);
      }

      @Override
      public MapCodec<ChestSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         ChestModel $$1 = new ChestModel($$0.entityModelSet().bakeLayer(ModelLayers.CHEST));
         Material $$2 = Sheets.CHEST_MAPPER.apply(this.texture);
         return new ChestSpecialRenderer($$0.materials(), $$1, $$2, this.openness);
      }
   }
}
