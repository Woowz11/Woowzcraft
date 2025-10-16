package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Set;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BedRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

public class BedSpecialRenderer implements NoDataSpecialModelRenderer {
   private final BedRenderer bedRenderer;
   private final Material material;

   public BedSpecialRenderer(BedRenderer $$0, Material $$1) {
      this.bedRenderer = $$0;
      this.material = $$1;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      this.bedRenderer.submitSpecial($$1, $$2, $$3, $$4, this.material, $$6);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      this.bedRenderer.getExtents($$0);
   }

   public static record Unbaked(ResourceLocation texture) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<BedSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(ResourceLocation.CODEC.fieldOf("texture").forGetter(BedSpecialRenderer.Unbaked::texture))
               .apply($$0, BedSpecialRenderer.Unbaked::new)
      );

      public Unbaked(DyeColor $$0) {
         this(Sheets.colorToResourceMaterial($$0));
      }

      @Override
      public MapCodec<BedSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new BedSpecialRenderer(new BedRenderer($$0), Sheets.BED_MAPPER.apply(this.texture));
      }
   }
}
