package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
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
import org.joml.Vector3f;

public class SubmitNodeStorage implements SubmitNodeCollector {
   private final Int2ObjectAVLTreeMap<SubmitNodeCollection> submitsPerOrder = new Int2ObjectAVLTreeMap<>();

   public SubmitNodeCollection order(int $$0) {
      return this.submitsPerOrder.computeIfAbsent($$0, $$0x -> new SubmitNodeCollection(this));
   }

   @Override
   public void submitHitbox(PoseStack $$0, EntityRenderState $$1, HitboxesRenderState $$2) {
      this.order(0).submitHitbox($$0, $$1, $$2);
   }

   @Override
   public void submitShadow(PoseStack $$0, float $$1, List<EntityRenderState.ShadowPiece> $$2) {
      this.order(0).submitShadow($$0, $$1, $$2);
   }

   @Override
   public void submitNameTag(PoseStack $$0, @Nullable Vec3 $$1, int $$2, Component $$3, boolean $$4, int $$5, double $$6, CameraRenderState $$7) {
      this.order(0).submitNameTag($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   @Override
   public void submitText(
      PoseStack $$0, float $$1, float $$2, FormattedCharSequence $$3, boolean $$4, Font.DisplayMode $$5, int $$6, int $$7, int $$8, int $$9
   ) {
      this.order(0).submitText($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9);
   }

   @Override
   public void submitFlame(PoseStack $$0, EntityRenderState $$1, Quaternionf $$2) {
      this.order(0).submitFlame($$0, $$1, $$2);
   }

   @Override
   public void submitLeash(PoseStack $$0, EntityRenderState.LeashState $$1) {
      this.order(0).submitLeash($$0, $$1);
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
      this.order(0).submitModel($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9);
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
      ModelFeatureRenderer.CrumblingOverlay $$9,
      int $$10
   ) {
      this.order(0).submitModelPart($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10);
   }

   @Override
   public void submitBlock(PoseStack $$0, BlockState $$1, int $$2, int $$3, int $$4) {
      this.order(0).submitBlock($$0, $$1, $$2, $$3, $$4);
   }

   @Override
   public void submitMovingBlock(PoseStack $$0, MovingBlockRenderState $$1) {
      this.order(0).submitMovingBlock($$0, $$1);
   }

   @Override
   public void submitBlockModel(PoseStack $$0, RenderType $$1, BlockStateModel $$2, float $$3, float $$4, float $$5, int $$6, int $$7, int $$8) {
      this.order(0).submitBlockModel($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   @Override
   public void submitItem(
      PoseStack $$0, ItemDisplayContext $$1, int $$2, int $$3, int $$4, int[] $$5, List<BakedQuad> $$6, RenderType $$7, ItemStackRenderState.FoilType $$8
   ) {
      this.order(0).submitItem($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   @Override
   public void submitCustomGeometry(PoseStack $$0, RenderType $$1, SubmitNodeCollector.CustomGeometryRenderer $$2) {
      this.order(0).submitCustomGeometry($$0, $$1, $$2);
   }

   @Override
   public void submitParticleGroup(SubmitNodeCollector.ParticleGroupRenderer $$0) {
      this.order(0).submitParticleGroup($$0);
   }

   public void clear() {
      this.submitsPerOrder.values().forEach(SubmitNodeCollection::clear);
   }

   public void endFrame() {
      this.submitsPerOrder.values().removeIf($$0 -> !$$0.wasUsed());
      this.submitsPerOrder.values().forEach(SubmitNodeCollection::endFrame);
   }

   public Int2ObjectAVLTreeMap<SubmitNodeCollection> getSubmitsPerOrder() {
      return this.submitsPerOrder;
   }

   public static record BlockModelSubmit(
      PoseStack.Pose pose, RenderType renderType, BlockStateModel model, float r, float g, float b, int lightCoords, int overlayCoords, int outlineColor
   ) {
   }

   public static record BlockSubmit(PoseStack.Pose pose, BlockState state, int lightCoords, int overlayCoords, int outlineColor) {
   }

   public static record CustomGeometrySubmit(PoseStack.Pose pose, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
   }

   public static record FlameSubmit(PoseStack.Pose pose, EntityRenderState entityRenderState, Quaternionf rotation) {
   }

   public static record HitboxSubmit(Matrix4f pose, EntityRenderState entityRenderState, HitboxesRenderState hitboxesRenderState) {
   }

   public static record ItemSubmit(
      PoseStack.Pose pose,
      ItemDisplayContext displayContext,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      int[] tintLayers,
      List<BakedQuad> quads,
      RenderType renderType,
      ItemStackRenderState.FoilType foilType
   ) {
   }

   public static record LeashSubmit(Matrix4f pose, EntityRenderState.LeashState leashState) {
   }

   public static record ModelPartSubmit(
      PoseStack.Pose pose,
      ModelPart modelPart,
      int lightCoords,
      int overlayCoords,
      @Nullable TextureAtlasSprite sprite,
      boolean sheeted,
      boolean hasFoil,
      int tintedColor,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
      int outlineColor
   ) {
   }

   public static record ModelSubmit<S>(
      PoseStack.Pose pose,
      Model<? super S> model,
      S state,
      int lightCoords,
      int overlayCoords,
      int tintedColor,
      @Nullable TextureAtlasSprite sprite,
      int outlineColor,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
   ) {
   }

   public static record MovingBlockSubmit(Matrix4f pose, MovingBlockRenderState movingBlockRenderState) {
   }

   public static record NameTagSubmit(
      Matrix4f pose, float x, float y, Component text, int lightCoords, int color, int backgroundColor, double distanceToCameraSq
   ) {
   }

   public static record ShadowSubmit(Matrix4f pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
   }

   public static record TextSubmit(
      Matrix4f pose,
      float x,
      float y,
      FormattedCharSequence string,
      boolean dropShadow,
      Font.DisplayMode displayMode,
      int lightCoords,
      int color,
      int backgroundColor,
      int outlineColor
   ) {
   }

   public static record TranslucentModelSubmit<S>(SubmitNodeStorage.ModelSubmit<S> modelSubmit, RenderType renderType, Vector3f position) {
   }
}
