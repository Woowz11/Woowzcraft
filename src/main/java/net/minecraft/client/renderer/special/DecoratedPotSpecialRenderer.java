package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.joml.Vector3f;

public class DecoratedPotSpecialRenderer implements SpecialModelRenderer<PotDecorations> {
   private final DecoratedPotRenderer decoratedPotRenderer;

   public DecoratedPotSpecialRenderer(DecoratedPotRenderer $$0) {
      this.decoratedPotRenderer = $$0;
   }

   @Nullable
   public PotDecorations extractArgument(ItemStack $$0) {
      return $$0.get(DataComponents.POT_DECORATIONS);
   }

   public void submit(@Nullable PotDecorations $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, boolean $$6, int $$7) {
      this.decoratedPotRenderer.submit($$2, $$3, $$4, $$5, (PotDecorations)Objects.requireNonNullElse($$0, PotDecorations.EMPTY), $$7);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      this.decoratedPotRenderer.getExtents($$0);
   }

   public static record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<DecoratedPotSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new DecoratedPotSpecialRenderer.Unbaked());

      @Override
      public MapCodec<DecoratedPotSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new DecoratedPotSpecialRenderer(new DecoratedPotRenderer($$0));
      }
   }
}
