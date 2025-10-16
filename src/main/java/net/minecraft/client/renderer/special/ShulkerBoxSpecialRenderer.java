package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Set;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;

public class ShulkerBoxSpecialRenderer implements NoDataSpecialModelRenderer {
   private final ShulkerBoxRenderer shulkerBoxRenderer;
   private final float openness;
   private final Direction orientation;
   private final Material material;

   public ShulkerBoxSpecialRenderer(ShulkerBoxRenderer $$0, float $$1, Direction $$2, Material $$3) {
      this.shulkerBoxRenderer = $$0;
      this.openness = $$1;
      this.orientation = $$2;
      this.material = $$3;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      this.shulkerBoxRenderer.submit($$1, $$2, $$3, $$4, this.orientation, this.openness, null, this.material, $$6);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      this.shulkerBoxRenderer.getExtents(this.orientation, this.openness, $$0);
   }

   public static record Unbaked(ResourceLocation texture, float openness, Direction orientation) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<ShulkerBoxSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("texture").forGetter(ShulkerBoxSpecialRenderer.Unbaked::texture),
                  Codec.FLOAT.optionalFieldOf("openness", Float.valueOf(0.0F)).forGetter(ShulkerBoxSpecialRenderer.Unbaked::openness),
                  Direction.CODEC.optionalFieldOf("orientation", Direction.UP).forGetter(ShulkerBoxSpecialRenderer.Unbaked::orientation)
               )
               .apply($$0, ShulkerBoxSpecialRenderer.Unbaked::new)
      );

      public Unbaked() {
         this(ResourceLocation.withDefaultNamespace("shulker"), 0.0F, Direction.UP);
      }

      public Unbaked(DyeColor $$0) {
         this(Sheets.colorToShulkerMaterial($$0), 0.0F, Direction.UP);
      }

      @Override
      public MapCodec<ShulkerBoxSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new ShulkerBoxSpecialRenderer(new ShulkerBoxRenderer($$0), this.openness, this.orientation, Sheets.SHULKER_MAPPER.apply(this.texture));
      }
   }
}
