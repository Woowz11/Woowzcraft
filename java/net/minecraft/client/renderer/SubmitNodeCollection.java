package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelPartFeatureRenderer;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class SubmitNodeCollection implements OrderedSubmitNodeCollector {
   private final List<SubmitNodeStorage.ShadowSubmit> shadowSubmits = new ArrayList();
   private final List<SubmitNodeStorage.FlameSubmit> flameSubmits = new ArrayList();
   private final NameTagFeatureRenderer.Storage nameTagSubmits = new NameTagFeatureRenderer.Storage();
   private final List<SubmitNodeStorage.TextSubmit> textSubmits = new ArrayList();
   private final List<SubmitNodeStorage.HitboxSubmit> hitboxSubmits = new ArrayList();
   private final List<SubmitNodeStorage.LeashSubmit> leashSubmits = new ArrayList();
   private final List<SubmitNodeStorage.BlockSubmit> blockSubmits = new ArrayList();
   private final List<SubmitNodeStorage.MovingBlockSubmit> movingBlockSubmits = new ArrayList();
   private final List<SubmitNodeStorage.BlockModelSubmit> blockModelSubmits = new ArrayList();
   private final List<SubmitNodeStorage.ItemSubmit> itemSubmits = new ArrayList();
   private final List<SubmitNodeCollector.ParticleGroupRenderer> particleGroupRenderers = new ArrayList();
   private final ModelFeatureRenderer.Storage modelSubmits = new ModelFeatureRenderer.Storage();
   private final ModelPartFeatureRenderer.Storage modelPartSubmits = new ModelPartFeatureRenderer.Storage();
   private final CustomFeatureRenderer.Storage customGeometrySubmits = new CustomFeatureRenderer.Storage();
   private final SubmitNodeStorage submitNodeStorage;
   private boolean wasUsed = false;

   public SubmitNodeCollection(SubmitNodeStorage $$0) {
      this.submitNodeStorage = $$0;
   }

   @Override
   public void submitHitbox(PoseStack $$0, EntityRenderState $$1, HitboxesRenderState $$2) {
      this.wasUsed = true;
      this.hitboxSubmits.add(new SubmitNodeStorage.HitboxSubmit(new Matrix4f($$0.last().pose()), $$1, $$2));
   }

   @Override
   public void submitShadow(PoseStack $$0, float $$1, List<EntityRenderState.ShadowPiece> $$2) {
      this.wasUsed = true;
      PoseStack.Pose $$3 = $$0.last();
      this.shadowSubmits.add(new SubmitNodeStorage.ShadowSubmit(new Matrix4f($$3.pose()), $$1, $$2));
   }

   @Override
   public void submitNameTag(PoseStack $$0, @Nullable Vec3 $$1, int $$2, Component $$3, boolean $$4, int $$5, double $$6, CameraRenderState $$7) {
      this.wasUsed = true;
      this.nameTagSubmits.add($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   @Override
   public void submitText(
      PoseStack $$0, float $$1, float $$2, FormattedCharSequence $$3, boolean $$4, Font.DisplayMode $$5, int $$6, int $$7, int $$8, int $$9
   ) {
      this.wasUsed = true;
      this.textSubmits.add(new SubmitNodeStorage.TextSubmit(new Matrix4f($$0.last().pose()), $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9));
   }

   @Override
   public void submitFlame(PoseStack $$0, EntityRenderState $$1, Quaternionf $$2) {
      this.wasUsed = true;
      this.flameSubmits.add(new SubmitNodeStorage.FlameSubmit($$0.last().copy(), $$1, $$2));
   }

   @Override
   public void submitLeash(PoseStack $$0, EntityRenderState.LeashState $$1) {
      this.wasUsed = true;
      this.leashSubmits.add(new SubmitNodeStorage.LeashSubmit(new Matrix4f($$0.last().pose()), $$1));
   }

   @Override
   public <S> void submitModel(
      Model<? super S> $$0,
      S $$1,
      PoseStack $$2,
      RenderType $$3,
      int $$4,
      int $$5,
      int $$6,
      @Nullable TextureAtlasSprite $$7,
      int $$8,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$9
   ) {
      this.wasUsed = true;
      SubmitNodeStorage.ModelSubmit<S> $$10 = new SubmitNodeStorage.ModelSubmit<>($$2.last().copy(), $$0, $$1, $$4, $$5, $$6, $$7, $$8, $$9);
      this.modelSubmits.add($$3, $$10);
   }

   @Override
   public void submitModelPart(
      ModelPart $$0,
      PoseStack $$1,
      RenderType $$2,
      int $$3,
      int $$4,
      @Nullable TextureAtlasSprite $$5,
      boolean $$6,
      boolean $$7,
      int $$8,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$9,
      int $$10
   ) {
      this.wasUsed = true;
      this.modelPartSubmits.add($$2, new SubmitNodeStorage.ModelPartSubmit($$1.last().copy(), $$0, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10));
   }

   @Override
   public void submitBlock(PoseStack $$0, BlockState $$1, int $$2, int $$3, int $$4) {
      this.wasUsed = true;
      this.blockSubmits.add(new SubmitNodeStorage.BlockSubmit($$0.last().copy(), $$1, $$2, $$3, $$4));
      ((SpecialBlockModelRenderer)Minecraft.getInstance().getModelManager().specialBlockModelRenderer().get())
         .renderByBlock($$1.getBlock(), ItemDisplayContext.NONE, $$0, this.submitNodeStorage, $$2, $$3, $$4);
   }

   @Override
   public void submitMovingBlock(PoseStack $$0, MovingBlockRenderState $$1) {
      this.wasUsed = true;
      this.movingBlockSubmits.add(new SubmitNodeStorage.MovingBlockSubmit(new Matrix4f($$0.last().pose()), $$1));
   }

   @Override
   public void submitBlockModel(PoseStack $$0, RenderType $$1, BlockStateModel $$2, float $$3, float $$4, float $$5, int $$6, int $$7, int $$8) {
      this.wasUsed = true;
      this.blockModelSubmits.add(new SubmitNodeStorage.BlockModelSubmit($$0.last().copy(), $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8));
   }

   @Override
   public void submitItem(
      PoseStack $$0, ItemDisplayContext $$1, int $$2, int $$3, int $$4, int[] $$5, List<BakedQuad> $$6, RenderType $$7, ItemStackRenderState.FoilType $$8
   ) {
      this.wasUsed = true;
      this.itemSubmits.add(new SubmitNodeStorage.ItemSubmit($$0.last().copy(), $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8));
   }

   @Override
   public void submitCustomGeometry(PoseStack $$0, RenderType $$1, SubmitNodeCollector.CustomGeometryRenderer $$2) {
      this.wasUsed = true;
      this.customGeometrySubmits.add($$0, $$1, $$2);
   }

   @Override
   public void submitParticleGroup(SubmitNodeCollector.ParticleGroupRenderer $$0) {
      this.wasUsed = true;
      this.particleGroupRenderers.add($$0);
   }

   public List<SubmitNodeStorage.ShadowSubmit> getShadowSubmits() {
      return this.shadowSubmits;
   }

   public List<SubmitNodeStorage.FlameSubmit> getFlameSubmits() {
      return this.flameSubmits;
   }

   public NameTagFeatureRenderer.Storage getNameTagSubmits() {
      return this.nameTagSubmits;
   }

   public List<SubmitNodeStorage.TextSubmit> getTextSubmits() {
      return this.textSubmits;
   }

   public List<SubmitNodeStorage.HitboxSubmit> getHitboxSubmits() {
      return this.hitboxSubmits;
   }

   public List<SubmitNodeStorage.LeashSubmit> getLeashSubmits() {
      return this.leashSubmits;
   }

   public List<SubmitNodeStorage.BlockSubmit> getBlockSubmits() {
      return this.blockSubmits;
   }

   public List<SubmitNodeStorage.MovingBlockSubmit> getMovingBlockSubmits() {
      return this.movingBlockSubmits;
   }

   public List<SubmitNodeStorage.BlockModelSubmit> getBlockModelSubmits() {
      return this.blockModelSubmits;
   }

   public ModelPartFeatureRenderer.Storage getModelPartSubmits() {
      return this.modelPartSubmits;
   }

   public List<SubmitNodeStorage.ItemSubmit> getItemSubmits() {
      return this.itemSubmits;
   }

   public List<SubmitNodeCollector.ParticleGroupRenderer> getParticleGroupRenderers() {
      return this.particleGroupRenderers;
   }

   public ModelFeatureRenderer.Storage getModelSubmits() {
      return this.modelSubmits;
   }

   public CustomFeatureRenderer.Storage getCustomGeometrySubmits() {
      return this.customGeometrySubmits;
   }

   public boolean wasUsed() {
      return this.wasUsed;
   }

   public void clear() {
      this.shadowSubmits.clear();
      this.flameSubmits.clear();
      this.nameTagSubmits.clear();
      this.textSubmits.clear();
      this.hitboxSubmits.clear();
      this.leashSubmits.clear();
      this.blockSubmits.clear();
      this.movingBlockSubmits.clear();
      this.blockModelSubmits.clear();
      this.itemSubmits.clear();
      this.particleGroupRenderers.clear();
      this.modelSubmits.clear();
      this.customGeometrySubmits.clear();
      this.modelPartSubmits.clear();
   }

   public void endFrame() {
      this.modelSubmits.endFrame();
      this.modelPartSubmits.endFrame();
      this.customGeometrySubmits.endFrame();
      this.wasUsed = false;
   }
}
