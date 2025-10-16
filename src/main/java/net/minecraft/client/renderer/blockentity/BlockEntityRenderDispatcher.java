package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;

public class BlockEntityRenderDispatcher implements ResourceManagerReloadListener {
   private Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> renderers = ImmutableMap.of();
   private final Font font;
   private final Supplier<EntityModelSet> entityModelSet;
   private Vec3 cameraPos;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final ItemModelResolver itemModelResolver;
   private final ItemRenderer itemRenderer;
   private final EntityRenderDispatcher entityRenderer;
   private final MaterialSet materials;
   private final PlayerSkinRenderCache playerSkinRenderCache;

   public BlockEntityRenderDispatcher(
      Font $$0,
      Supplier<EntityModelSet> $$1,
      BlockRenderDispatcher $$2,
      ItemModelResolver $$3,
      ItemRenderer $$4,
      EntityRenderDispatcher $$5,
      MaterialSet $$6,
      PlayerSkinRenderCache $$7
   ) {
      this.itemRenderer = $$4;
      this.itemModelResolver = $$3;
      this.entityRenderer = $$5;
      this.font = $$0;
      this.entityModelSet = $$1;
      this.blockRenderDispatcher = $$2;
      this.materials = $$6;
      this.playerSkinRenderCache = $$7;
   }

   @Nullable
   public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getRenderer(E $$0) {
      return (BlockEntityRenderer<E, S>)this.renderers.get($$0.getType());
   }

   @Nullable
   public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getRenderer(S $$0) {
      return (BlockEntityRenderer<E, S>)this.renderers.get($$0.blockEntityType);
   }

   public void prepare(Camera $$0) {
      this.cameraPos = $$0.getPosition();
   }

   @Nullable
   public <E extends BlockEntity, S extends BlockEntityRenderState> S tryExtractRenderState(
      E $$0, float $$1, @Nullable ModelFeatureRenderer.CrumblingOverlay $$2
   ) {
      BlockEntityRenderer<E, S> $$3 = this.getRenderer($$0);
      if ($$3 == null) {
         return null;
      } else if (!$$0.hasLevel() || !$$0.getType().isValid($$0.getBlockState())) {
         return null;
      } else if (!$$3.shouldRender($$0, this.cameraPos)) {
         return null;
      } else {
         Vec3 $$4 = this.cameraPos;
         S $$5 = $$3.createRenderState();
         $$3.extractRenderState($$0, $$5, $$1, $$4, $$2);
         return $$5;
      }
   }

   public <S extends BlockEntityRenderState> void submit(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      BlockEntityRenderer<?, S> $$4 = this.getRenderer($$0);
      if ($$4 != null) {
         try {
            $$4.submit($$0, $$1, $$2, $$3);
         } catch (Throwable var9) {
            CrashReport $$6 = CrashReport.forThrowable(var9, "Rendering Block Entity");
            CrashReportCategory $$7 = $$6.addCategory("Block Entity Details");
            $$0.fillCrashReportCategory($$7);
            throw new ReportedException($$6);
         }
      }
   }

   @Override
   public void onResourceManagerReload(ResourceManager $$0) {
      BlockEntityRendererProvider.Context $$1 = new BlockEntityRendererProvider.Context(
         this,
         this.blockRenderDispatcher,
         this.itemModelResolver,
         this.itemRenderer,
         this.entityRenderer,
         (EntityModelSet)this.entityModelSet.get(),
         this.font,
         this.materials,
         this.playerSkinRenderCache
      );
      this.renderers = BlockEntityRenderers.createEntityRenderers($$1);
   }
}
