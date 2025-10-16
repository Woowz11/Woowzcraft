package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.SkullBlock;
import org.joml.Vector3f;

public class SkullSpecialRenderer implements NoDataSpecialModelRenderer {
   private final SkullModelBase model;
   private final float animation;
   private final RenderType renderType;

   public SkullSpecialRenderer(SkullModelBase $$0, float $$1, RenderType $$2) {
      this.model = $$0;
      this.animation = $$1;
      this.renderType = $$2;
   }

   @Override
   public void submit(ItemDisplayContext $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, boolean $$5, int $$6) {
      SkullBlockRenderer.submitSkull(null, 180.0F, this.animation, $$1, $$2, $$3, this.model, this.renderType, $$6, null);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.translate(0.5F, 0.0F, 0.5F);
      $$1.scale(-1.0F, -1.0F, 1.0F);
      SkullModelBase.State $$2 = new SkullModelBase.State();
      $$2.animationPos = this.animation;
      $$2.yRot = 180.0F;
      this.model.setupAnim($$2);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   public static record Unbaked(SkullBlock.Type kind, Optional<ResourceLocation> textureOverride, float animation) implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<SkullSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  SkullBlock.Type.CODEC.fieldOf("kind").forGetter(SkullSpecialRenderer.Unbaked::kind),
                  ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(SkullSpecialRenderer.Unbaked::textureOverride),
                  Codec.FLOAT.optionalFieldOf("animation", Float.valueOf(0.0F)).forGetter(SkullSpecialRenderer.Unbaked::animation)
               )
               .apply($$0, SkullSpecialRenderer.Unbaked::new)
      );

      public Unbaked(SkullBlock.Type $$0) {
         this($$0, Optional.empty(), 0.0F);
      }

      @Override
      public MapCodec<SkullSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Nullable
      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         SkullModelBase $$1 = SkullBlockRenderer.createModel($$0.entityModelSet(), this.kind);
         ResourceLocation $$2 = (ResourceLocation)this.textureOverride
            .map($$0x -> $$0x.withPath((UnaryOperator<String>)($$0xx -> "textures/entity/" + $$0xx + ".png")))
            .orElse(null);
         if ($$1 == null) {
            return null;
         } else {
            RenderType $$3 = SkullBlockRenderer.getSkullRenderType(this.kind, $$2);
            return new SkullSpecialRenderer($$1, this.animation, $$3);
         }
      }
   }
}
