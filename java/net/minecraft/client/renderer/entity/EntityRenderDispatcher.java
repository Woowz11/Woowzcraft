package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.runtime.SwitchBootstraps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class EntityRenderDispatcher implements ResourceManagerReloadListener {
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers = ImmutableMap.of();
   private Map<PlayerModelType, AvatarRenderer<AbstractClientPlayer>> playerRenderers = Map.of();
   private Map<PlayerModelType, AvatarRenderer<ClientMannequin>> mannequinRenderers = Map.of();
   public final TextureManager textureManager;
   @Nullable
   public Camera camera;
   public Entity crosshairPickEntity;
   private final ItemModelResolver itemModelResolver;
   private final MapRenderer mapRenderer;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final ItemInHandRenderer itemInHandRenderer;
   private final AtlasManager atlasManager;
   private final Font font;
   public final Options options;
   private final Supplier<EntityModelSet> entityModels;
   private final EquipmentAssetManager equipmentAssets;
   private final PlayerSkinRenderCache playerSkinRenderCache;

   public <E extends Entity> int getPackedLightCoords(E $$0, float $$1) {
      return this.getRenderer($$0).getPackedLightCoords($$0, $$1);
   }

   public EntityRenderDispatcher(
      Minecraft $$0,
      TextureManager $$1,
      ItemModelResolver $$2,
      ItemRenderer $$3,
      MapRenderer $$4,
      BlockRenderDispatcher $$5,
      AtlasManager $$6,
      Font $$7,
      Options $$8,
      Supplier<EntityModelSet> $$9,
      EquipmentAssetManager $$10,
      PlayerSkinRenderCache $$11
   ) {
      this.textureManager = $$1;
      this.itemModelResolver = $$2;
      this.mapRenderer = $$4;
      this.atlasManager = $$6;
      this.playerSkinRenderCache = $$11;
      this.itemInHandRenderer = new ItemInHandRenderer($$0, this, $$3, $$2);
      this.blockRenderDispatcher = $$5;
      this.font = $$7;
      this.options = $$8;
      this.entityModels = $$9;
      this.equipmentAssets = $$10;
   }

   public <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T $$0) {
      Objects.requireNonNull($$0);
      byte var3 = 0;

      return (EntityRenderer<? super T, ?>)(switch(SwitchBootstraps.typeSwitch<"typeSwitch",AbstractClientPlayer,ClientMannequin>($$0, var3)) {
         case 0 -> {
            AbstractClientPlayer $$1 = (AbstractClientPlayer)$$0;
            yield this.getAvatarRenderer(this.playerRenderers, $$1);
         }
         case 1 -> {
            ClientMannequin $$2 = (ClientMannequin)$$0;
            yield this.getAvatarRenderer(this.mannequinRenderers, $$2);
         }
         default -> (EntityRenderer)this.renderers.get($$0.getType());
      });
   }

   public AvatarRenderer<AbstractClientPlayer> getPlayerRenderer(AbstractClientPlayer $$0) {
      return this.getAvatarRenderer(this.playerRenderers, $$0);
   }

   private <T extends Avatar & ClientAvatarEntity> AvatarRenderer<T> getAvatarRenderer(Map<PlayerModelType, AvatarRenderer<T>> $$0, T $$1) {
      PlayerModelType $$2 = $$1.getSkin().model();
      AvatarRenderer<T> $$3 = (AvatarRenderer)$$0.get($$2);
      return $$3 != null ? $$3 : (AvatarRenderer)$$0.get(PlayerModelType.WIDE);
   }

   public <S extends EntityRenderState> EntityRenderer<?, ? super S> getRenderer(S $$0) {
      if ($$0 instanceof AvatarRenderState $$1) {
         PlayerModelType $$2 = $$1.skin.model();
         EntityRenderer<? extends Avatar, ?> $$3 = (EntityRenderer)this.playerRenderers.get($$2);
         return $$3 != null ? $$3 : (EntityRenderer)this.playerRenderers.get(PlayerModelType.WIDE);
      } else {
         return (EntityRenderer<?, ? super S>)this.renderers.get($$0.entityType);
      }
   }

   public void prepare(Camera $$0, Entity $$1) {
      this.camera = $$0;
      this.crosshairPickEntity = $$1;
   }

   public <E extends Entity> boolean shouldRender(E $$0, Frustum $$1, double $$2, double $$3, double $$4) {
      EntityRenderer<? super E, ?> $$5 = this.getRenderer($$0);
      return $$5.shouldRender($$0, $$1, $$2, $$3, $$4);
   }

   public <E extends Entity> EntityRenderState extractEntity(E $$0, float $$1) {
      EntityRenderer<? super E, ?> $$2 = this.getRenderer($$0);

      try {
         return $$2.createRenderState($$0, $$1);
      } catch (Throwable var8) {
         CrashReport $$4 = CrashReport.forThrowable(var8, "Extracting render state for an entity in world");
         CrashReportCategory $$5 = $$4.addCategory("Entity being extracted");
         $$0.fillCrashReportCategory($$5);
         CrashReportCategory $$6 = this.fillRendererDetails($$2, $$4);
         $$6.setDetail("Delta", $$1);
         throw new ReportedException($$4);
      }
   }

   public <S extends EntityRenderState> void submit(S $$0, CameraRenderState $$1, double $$2, double $$3, double $$4, PoseStack $$5, SubmitNodeCollector $$6) {
      EntityRenderer<?, ? super S> $$7 = this.getRenderer($$0);

      try {
         Vec3 $$8 = $$7.getRenderOffset($$0);
         double $$9 = $$2 + $$8.x();
         double $$10 = $$3 + $$8.y();
         double $$11 = $$4 + $$8.z();
         $$5.pushPose();
         $$5.translate($$9, $$10, $$11);
         $$7.submit($$0, $$5, $$6, $$1);
         if ($$0.displayFireAnimation) {
            $$6.submitFlame($$5, $$0, Mth.rotationAroundAxis(Mth.Y_AXIS, $$1.orientation, new Quaternionf()));
         }

         if ($$0 instanceof AvatarRenderState) {
            $$5.translate(-$$8.x(), -$$8.y(), -$$8.z());
         }

         if (!$$0.shadowPieces.isEmpty()) {
            $$6.submitShadow($$5, $$0.shadowRadius, $$0.shadowPieces);
         }

         if (!($$0 instanceof AvatarRenderState)) {
            $$5.translate(-$$8.x(), -$$8.y(), -$$8.z());
         }

         if ($$0.hitboxesRenderState != null) {
            $$6.submitHitbox($$5, $$0, $$0.hitboxesRenderState);
         }

         $$5.popPose();
      } catch (Throwable var19) {
         CrashReport $$13 = CrashReport.forThrowable(var19, "Rendering entity in world");
         CrashReportCategory $$14 = $$13.addCategory("EntityRenderState being rendered");
         $$0.fillCrashReportCategory($$14);
         this.fillRendererDetails($$7, $$13);
         throw new ReportedException($$13);
      }
   }

   private <S extends EntityRenderState> CrashReportCategory fillRendererDetails(EntityRenderer<?, S> $$0, CrashReport $$1) {
      CrashReportCategory $$2 = $$1.addCategory("Renderer details");
      $$2.setDetail("Assigned renderer", $$0);
      return $$2;
   }

   public void resetCamera() {
      this.camera = null;
   }

   public double distanceToSqr(Entity $$0) {
      return this.camera.getPosition().distanceToSqr($$0.position());
   }

   public ItemInHandRenderer getItemInHandRenderer() {
      return this.itemInHandRenderer;
   }

   @Override
   public void onResourceManagerReload(ResourceManager $$0) {
      EntityRendererProvider.Context $$1 = new EntityRendererProvider.Context(
         this,
         this.itemModelResolver,
         this.mapRenderer,
         this.blockRenderDispatcher,
         $$0,
         (EntityModelSet)this.entityModels.get(),
         this.equipmentAssets,
         this.atlasManager,
         this.font,
         this.playerSkinRenderCache
      );
      this.renderers = EntityRenderers.createEntityRenderers($$1);
      this.playerRenderers = EntityRenderers.createAvatarRenderers($$1);
      this.mannequinRenderers = EntityRenderers.createAvatarRenderers($$1);
   }
}
