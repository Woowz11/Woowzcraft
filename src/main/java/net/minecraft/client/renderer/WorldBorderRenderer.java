package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.WorldBorderRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class WorldBorderRenderer {
   public static final ResourceLocation FORCEFIELD_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/forcefield.png");
   private boolean needsRebuild = true;
   private double lastMinX;
   private double lastMinZ;
   private double lastBorderMinX;
   private double lastBorderMaxX;
   private double lastBorderMinZ;
   private double lastBorderMaxZ;
   private final GpuBuffer worldBorderBuffer = RenderSystem.getDevice()
      .createBuffer(() -> "World border vertex buffer", 40, 16 * DefaultVertexFormat.POSITION_TEX.getVertexSize());
   private final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);

   private void rebuildWorldBorderBuffer(WorldBorderRenderState $$0, double $$1, double $$2, double $$3, float $$4, float $$5, float $$6) {
      try (ByteBufferBuilder $$7 = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 4 * 4)) {
         double $$8 = $$0.minX;
         double $$9 = $$0.maxX;
         double $$10 = $$0.minZ;
         double $$11 = $$0.maxZ;
         double $$12 = Math.max((double)Mth.floor($$2 - $$1), $$10);
         double $$13 = Math.min((double)Mth.ceil($$2 + $$1), $$11);
         float $$14 = (float)(Mth.floor($$12) & 1) * 0.5F;
         float $$15 = (float)($$13 - $$12) / 2.0F;
         double $$16 = Math.max((double)Mth.floor($$3 - $$1), $$8);
         double $$17 = Math.min((double)Mth.ceil($$3 + $$1), $$9);
         float $$18 = (float)(Mth.floor($$16) & 1) * 0.5F;
         float $$19 = (float)($$17 - $$16) / 2.0F;
         BufferBuilder $$20 = new BufferBuilder($$7, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         $$20.addVertex(0.0F, -$$4, (float)($$11 - $$12)).setUv($$18, $$5);
         $$20.addVertex((float)($$17 - $$16), -$$4, (float)($$11 - $$12)).setUv($$19 + $$18, $$5);
         $$20.addVertex((float)($$17 - $$16), $$4, (float)($$11 - $$12)).setUv($$19 + $$18, $$6);
         $$20.addVertex(0.0F, $$4, (float)($$11 - $$12)).setUv($$18, $$6);
         $$20.addVertex(0.0F, -$$4, 0.0F).setUv($$14, $$5);
         $$20.addVertex(0.0F, -$$4, (float)($$13 - $$12)).setUv($$15 + $$14, $$5);
         $$20.addVertex(0.0F, $$4, (float)($$13 - $$12)).setUv($$15 + $$14, $$6);
         $$20.addVertex(0.0F, $$4, 0.0F).setUv($$14, $$6);
         $$20.addVertex((float)($$17 - $$16), -$$4, 0.0F).setUv($$18, $$5);
         $$20.addVertex(0.0F, -$$4, 0.0F).setUv($$19 + $$18, $$5);
         $$20.addVertex(0.0F, $$4, 0.0F).setUv($$19 + $$18, $$6);
         $$20.addVertex((float)($$17 - $$16), $$4, 0.0F).setUv($$18, $$6);
         $$20.addVertex((float)($$9 - $$16), -$$4, (float)($$13 - $$12)).setUv($$14, $$5);
         $$20.addVertex((float)($$9 - $$16), -$$4, 0.0F).setUv($$15 + $$14, $$5);
         $$20.addVertex((float)($$9 - $$16), $$4, 0.0F).setUv($$15 + $$14, $$6);
         $$20.addVertex((float)($$9 - $$16), $$4, (float)($$13 - $$12)).setUv($$14, $$6);

         try (MeshData $$21 = $$20.buildOrThrow()) {
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.worldBorderBuffer.slice(), $$21.vertexBuffer());
         }

         this.lastBorderMinX = $$8;
         this.lastBorderMaxX = $$9;
         this.lastBorderMinZ = $$10;
         this.lastBorderMaxZ = $$11;
         this.lastMinX = $$16;
         this.lastMinZ = $$12;
         this.needsRebuild = false;
      }
   }

   public void extract(WorldBorder $$0, Vec3 $$1, double $$2, WorldBorderRenderState $$3) {
      $$3.minX = $$0.getMinX();
      $$3.maxX = $$0.getMaxX();
      $$3.minZ = $$0.getMinZ();
      $$3.maxZ = $$0.getMaxZ();
      if ((!($$1.x < $$3.maxX - $$2) || !($$1.x > $$3.minX + $$2) || !($$1.z < $$3.maxZ - $$2) || !($$1.z > $$3.minZ + $$2))
         && !($$1.x < $$3.minX - $$2)
         && !($$1.x > $$3.maxX + $$2)
         && !($$1.z < $$3.minZ - $$2)
         && !($$1.z > $$3.maxZ + $$2)) {
         $$3.alpha = 1.0 - $$0.getDistanceToBorder($$1.x, $$1.z) / $$2;
         $$3.alpha = Math.pow($$3.alpha, 4.0);
         $$3.alpha = Mth.clamp($$3.alpha, 0.0, 1.0);
         $$3.tint = $$0.getStatus().getColor();
      } else {
         $$3.alpha = 0.0;
      }
   }

   public void render(WorldBorderRenderState $$0, Vec3 $$1, double $$2, double $$3) {
      if (!($$0.alpha <= 0.0)) {
         double $$4 = $$1.x;
         double $$5 = $$1.z;
         float $$6 = (float)$$3;
         float $$7 = (float)ARGB.red($$0.tint) / 255.0F;
         float $$8 = (float)ARGB.green($$0.tint) / 255.0F;
         float $$9 = (float)ARGB.blue($$0.tint) / 255.0F;
         float $$10 = (float)(Util.getMillis() % 3000L) / 3000.0F;
         float $$11 = (float)(-Mth.frac($$1.y * 0.5));
         float $$12 = $$11 + $$6;
         if (this.shouldRebuildWorldBorderBuffer($$0)) {
            this.rebuildWorldBorderBuffer($$0, $$2, $$5, $$4, $$6, $$12, $$11);
         }

         TextureManager $$13 = Minecraft.getInstance().getTextureManager();
         AbstractTexture $$14 = $$13.getTexture(FORCEFIELD_LOCATION);
         $$14.setUseMipmaps(false);
         RenderPipeline $$15 = RenderPipelines.WORLD_BORDER;
         RenderTarget $$16 = Minecraft.getInstance().getMainRenderTarget();
         RenderTarget $$17 = Minecraft.getInstance().levelRenderer.getWeatherTarget();
         GpuTextureView $$18;
         GpuTextureView $$19;
         if ($$17 != null) {
            $$18 = $$17.getColorTextureView();
            $$19 = $$17.getDepthTextureView();
         } else {
            $$18 = $$16.getColorTextureView();
            $$19 = $$16.getDepthTextureView();
         }

         GpuBuffer $$22 = this.indices.getBuffer(6);
         GpuBufferSlice $$23 = RenderSystem.getDynamicUniforms()
            .writeTransform(
               RenderSystem.getModelViewMatrix(),
               new Vector4f($$7, $$8, $$9, (float)$$0.alpha),
               new Vector3f((float)(this.lastMinX - $$4), (float)(-$$1.y), (float)(this.lastMinZ - $$5)),
               new Matrix4f().translation($$10, $$10, 0.0F),
               0.0F
            );

         try (RenderPass $$24 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "World border", $$18, OptionalInt.empty(), $$19, OptionalDouble.empty())) {
            $$24.setPipeline($$15);
            RenderSystem.bindDefaultUniforms($$24);
            $$24.setUniform("DynamicTransforms", $$23);
            $$24.setIndexBuffer($$22, this.indices.type());
            $$24.bindSampler("Sampler0", $$14.getTextureView());
            $$24.setVertexBuffer(0, this.worldBorderBuffer);
            ArrayList<RenderPass.Draw<WorldBorderRenderer>> $$25 = new ArrayList();

            for(WorldBorderRenderState.DistancePerDirection $$26 : $$0.closestBorder($$4, $$5)) {
               if ($$26.distance() < $$2) {
                  int $$27 = $$26.direction().get2DDataValue();
                  $$25.add(new RenderPass.Draw(0, this.worldBorderBuffer, $$22, this.indices.type(), 6 * $$27, 6));
               }
            }

            $$24.drawMultipleIndexed($$25, null, null, Collections.emptyList(), this);
         }
      }
   }

   public void invalidate() {
      this.needsRebuild = true;
   }

   private boolean shouldRebuildWorldBorderBuffer(WorldBorderRenderState $$0) {
      return this.needsRebuild
         || $$0.minX != this.lastBorderMinX
         || $$0.minZ != this.lastBorderMinZ
         || $$0.maxX != this.lastBorderMaxX
         || $$0.maxZ != this.lastBorderMaxZ;
   }
}
