package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;
import org.joml.Vector3f;

public class PlayerHeadSpecialRenderer implements SpecialModelRenderer<PlayerSkinRenderCache.RenderInfo> {
   private final PlayerSkinRenderCache playerSkinRenderCache;
   private final SkullModelBase modelBase;

   PlayerHeadSpecialRenderer(PlayerSkinRenderCache $$0, SkullModelBase $$1) {
      this.playerSkinRenderCache = $$0;
      this.modelBase = $$1;
   }

   public void submit(
      @Nullable PlayerSkinRenderCache.RenderInfo $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, boolean $$6, int $$7
   ) {
      RenderType $$8 = $$0 != null ? $$0.renderType() : PlayerSkinRenderCache.DEFAULT_PLAYER_SKIN_RENDER_TYPE;
      SkullBlockRenderer.submitSkull(null, 180.0F, 0.0F, $$2, $$3, $$4, this.modelBase, $$8, $$7, null);
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.translate(0.5F, 0.0F, 0.5F);
      $$1.scale(-1.0F, -1.0F, 1.0F);
      this.modelBase.root().getExtentsForGui($$1, $$0);
   }

   @Nullable
   public PlayerSkinRenderCache.RenderInfo extractArgument(ItemStack $$0) {
      ResolvableProfile $$1 = $$0.get(DataComponents.PROFILE);
      return $$1 == null ? null : this.playerSkinRenderCache.getOrDefault($$1);
   }

   public static record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final MapCodec<PlayerHeadSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(PlayerHeadSpecialRenderer.Unbaked::new);

      @Override
      public MapCodec<PlayerHeadSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Nullable
      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         SkullModelBase $$1 = SkullBlockRenderer.createModel($$0.entityModelSet(), SkullBlock.Types.PLAYER);
         return $$1 == null ? null : new PlayerHeadSpecialRenderer($$0.playerSkinRenderCache(), $$1);
      }
   }
}
