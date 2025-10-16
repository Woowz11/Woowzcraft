package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3f;

public class BannerSpecialRenderer implements SpecialModelRenderer<BannerPatternLayers> {
   private final BannerRenderer bannerRenderer;
   private final DyeColor baseColor;

   public BannerSpecialRenderer(DyeColor $$0, BannerRenderer $$1) {
      this.bannerRenderer = $$1;
      this.baseColor = $$0;
   }

   @Nullable
   public BannerPatternLayers extractArgument(ItemStack $$0) {
      return $$0.get(DataComponents.BANNER_PATTERNS);
   }

   public void submit(
      @Nullable BannerPatternLayers $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, boolean $$6, int $$7
   ) {
      this.bannerRenderer
         .submitSpecial($$2, $$3, $$4, $$5, this.baseColor, (BannerPatternLayers)Objects.requireNonNullElse($$0, BannerPatternLayers.EMPTY), $$7);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      this.bannerRenderer.getExtents($$0);
   }

   public static record Unbaked(DyeColor baseColor) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<BannerSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(DyeColor.CODEC.fieldOf("color").forGetter(BannerSpecialRenderer.Unbaked::baseColor)).apply($$0, BannerSpecialRenderer.Unbaked::new)
      );

      @Override
      public MapCodec<BannerSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new BannerSpecialRenderer(this.baseColor, new BannerRenderer($$0));
      }
   }
}
