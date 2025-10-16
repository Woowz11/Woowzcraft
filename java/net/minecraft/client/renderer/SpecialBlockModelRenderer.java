package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;

public class SpecialBlockModelRenderer {
   public static final SpecialBlockModelRenderer EMPTY = new SpecialBlockModelRenderer(Map.of());
   private final Map<Block, SpecialModelRenderer<?>> renderers;

   public SpecialBlockModelRenderer(Map<Block, SpecialModelRenderer<?>> $$0) {
      this.renderers = $$0;
   }

   public static SpecialBlockModelRenderer vanilla(SpecialModelRenderer.BakingContext $$0) {
      return new SpecialBlockModelRenderer(SpecialModelRenderers.createBlockRenderers($$0));
   }

   public void renderByBlock(Block $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, int $$6) {
      SpecialModelRenderer<?> $$7 = (SpecialModelRenderer)this.renderers.get($$0);
      if ($$7 != null) {
         $$7.submit(null, $$1, $$2, $$3, $$4, $$5, false, $$6);
      }
   }
}
