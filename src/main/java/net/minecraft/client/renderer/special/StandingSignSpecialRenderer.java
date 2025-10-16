package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.joml.Vector3f;

public class StandingSignSpecialRenderer implements NoDataSpecialModelRenderer {
   private final MaterialSet materials;
   private final Model.Simple model;
   private final Material material;

   public StandingSignSpecialRenderer(MaterialSet $$0, Model.Simple $$1, Material $$2) {
      this.materials = $$0;
      this.model = $$1;
      this.material = $$2;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      SignRenderer.submitSpecial(this.materials, $$1, $$2, $$3, $$4, this.model, this.material);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      SignRenderer.applyInHandTransforms($$1);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   public static record Unbaked(WoodType woodType, Optional<ResourceLocation> texture) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<StandingSignSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  WoodType.CODEC.fieldOf("wood_type").forGetter(StandingSignSpecialRenderer.Unbaked::woodType),
                  ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(StandingSignSpecialRenderer.Unbaked::texture)
               )
               .apply($$0, StandingSignSpecialRenderer.Unbaked::new)
      );

      public Unbaked(WoodType $$0) {
         this($$0, Optional.empty());
      }

      @Override
      public MapCodec<StandingSignSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         Model.Simple $$1 = SignRenderer.createSignModel($$0.entityModelSet(), this.woodType, true);
         Material $$2 = (Material)this.texture.map(Sheets.SIGN_MAPPER::apply).orElseGet(() -> Sheets.getSignMaterial(this.woodType));
         return new StandingSignSpecialRenderer($$0.materials(), $$1, $$2);
      }
   }
}
