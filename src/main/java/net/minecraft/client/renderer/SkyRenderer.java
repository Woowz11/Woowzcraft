package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class SkyRenderer implements AutoCloseable {
   private static final ResourceLocation SUN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
   private static final ResourceLocation END_LIGHT_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_flash.png");
   private static final ResourceLocation MOON_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");
   private static final ResourceLocation END_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
   private static final float SKY_DISC_RADIUS = 512.0F;
   private static final int SKY_VERTICES = 10;
   private static final int STAR_COUNT = 1500;
   private static final float SUN_SIZE = 30.0F;
   private static final float SUN_HEIGHT = 100.0F;
   private static final float MOON_SIZE = 20.0F;
   private static final float MOON_HEIGHT = 100.0F;
   private static final int SUNRISE_STEPS = 16;
   private static final int END_SKY_QUAD_COUNT = 6;
   private static final float END_FLASH_HEIGHT = 100.0F;
   private static final float END_FLASH_SCALE = 60.0F;
   private final GpuBuffer starBuffer;
   private final RenderSystem.AutoStorageIndexBuffer starIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
   private final GpuBuffer topSkyBuffer;
   private final GpuBuffer bottomSkyBuffer;
   private final GpuBuffer endSkyBuffer;
   private final GpuBuffer sunBuffer;
   private final GpuBuffer moonBuffer;
   private final GpuBuffer sunriseBuffer;
   private final GpuBuffer endFlashBuffer;
   private final RenderSystem.AutoStorageIndexBuffer quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
   @Nullable
   private AbstractTexture sunTexture;
   @Nullable
   private AbstractTexture moonTexture;
   @Nullable
   private AbstractTexture endSkyTexture;
   @Nullable
   private AbstractTexture endFlashTexture;
   private int starIndexCount;

   public SkyRenderer() {
      this.starBuffer = this.buildStars();
      this.endSkyBuffer = buildEndSky();
      this.endFlashBuffer = this.buildEndFlashQuad();
      this.sunBuffer = this.buildSunQuad();
      this.moonBuffer = this.buildMoonPhases();
      this.sunriseBuffer = this.buildSunriseFan();

      try (ByteBufferBuilder $$0 = ByteBufferBuilder.exactlySized(10 * DefaultVertexFormat.POSITION.getVertexSize())) {
         BufferBuilder $$1 = new BufferBuilder($$0, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
         this.buildSkyDisc($$1, 16.0F);

         try (MeshData $$2 = $$1.buildOrThrow()) {
            this.topSkyBuffer = RenderSystem.getDevice().createBuffer(() -> "Top sky vertex buffer", 32, $$2.vertexBuffer());
         }

         $$1 = new BufferBuilder($$0, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
         this.buildSkyDisc($$1, -16.0F);

         try (MeshData $$3 = $$1.buildOrThrow()) {
            this.bottomSkyBuffer = RenderSystem.getDevice().createBuffer(() -> "Bottom sky vertex buffer", 32, $$3.vertexBuffer());
         }
      }
   }

   protected void initTextures() {
      this.endSkyTexture = this.getTexture(END_SKY_LOCATION);
      this.endFlashTexture = this.getTexture(END_LIGHT_LOCATION);
      this.sunTexture = this.getTexture(SUN_LOCATION);
      this.moonTexture = this.getTexture(MOON_LOCATION);
   }

   private AbstractTexture getTexture(ResourceLocation $$0) {
      TextureManager $$1 = Minecraft.getInstance().getTextureManager();
      AbstractTexture $$2 = $$1.getTexture($$0);
      $$2.setUseMipmaps(false);
      return $$2;
   }

   private GpuBuffer buildSunriseFan() {
      int $$0 = 18;
      int $$1 = DefaultVertexFormat.POSITION_COLOR.getVertexSize();

      GpuBuffer var16;
      try (ByteBufferBuilder $$2 = ByteBufferBuilder.exactlySized(18 * $$1)) {
         BufferBuilder $$3 = new BufferBuilder($$2, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
         int $$4 = ARGB.white(1.0F);
         int $$5 = ARGB.white(0.0F);
         $$3.addVertex(0.0F, 100.0F, 0.0F).setColor($$4);

         for(int $$6 = 0; $$6 <= 16; ++$$6) {
            float $$7 = (float)$$6 * (float) (Math.PI * 2) / 16.0F;
            float $$8 = Mth.sin($$7);
            float $$9 = Mth.cos($$7);
            $$3.addVertex($$8 * 120.0F, $$9 * 120.0F, -$$9 * 40.0F).setColor($$5);
         }

         try (MeshData $$10 = $$3.buildOrThrow()) {
            var16 = RenderSystem.getDevice().createBuffer(() -> "Sunrise/Sunset fan", 32, $$10.vertexBuffer());
         }
      }

      return var16;
   }

   private GpuBuffer buildSunQuad() {
      GpuBuffer var5;
      try (ByteBufferBuilder $$0 = ByteBufferBuilder.exactlySized(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
         BufferBuilder $$1 = new BufferBuilder($$0, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         Matrix4f $$2 = new Matrix4f();
         $$1.addVertex($$2, -1.0F, 0.0F, -1.0F).setUv(0.0F, 0.0F);
         $$1.addVertex($$2, 1.0F, 0.0F, -1.0F).setUv(1.0F, 0.0F);
         $$1.addVertex($$2, 1.0F, 0.0F, 1.0F).setUv(1.0F, 1.0F);
         $$1.addVertex($$2, -1.0F, 0.0F, 1.0F).setUv(0.0F, 1.0F);

         try (MeshData $$3 = $$1.buildOrThrow()) {
            var5 = RenderSystem.getDevice().createBuffer(() -> "Sun quad", 40, $$3.vertexBuffer());
         }
      }

      return var5;
   }

   private GpuBuffer buildMoonPhases() {
      int $$0 = 8;
      int $$1 = DefaultVertexFormat.POSITION_TEX.getVertexSize();

      GpuBuffer var18;
      try (ByteBufferBuilder $$2 = ByteBufferBuilder.exactlySized(32 * $$1)) {
         BufferBuilder $$3 = new BufferBuilder($$2, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         Matrix4f $$4 = new Matrix4f();

         for(int $$5 = 0; $$5 < 8; ++$$5) {
            int $$6 = $$5 % 4;
            int $$7 = $$5 / 4 % 2;
            float $$8 = (float)$$6 / 4.0F;
            float $$9 = (float)$$7 / 2.0F;
            float $$10 = (float)($$6 + 1) / 4.0F;
            float $$11 = (float)($$7 + 1) / 2.0F;
            $$3.addVertex($$4, -1.0F, 0.0F, 1.0F).setUv($$10, $$11);
            $$3.addVertex($$4, 1.0F, 0.0F, 1.0F).setUv($$8, $$11);
            $$3.addVertex($$4, 1.0F, 0.0F, -1.0F).setUv($$8, $$9);
            $$3.addVertex($$4, -1.0F, 0.0F, -1.0F).setUv($$10, $$9);
         }

         try (MeshData $$12 = $$3.buildOrThrow()) {
            var18 = RenderSystem.getDevice().createBuffer(() -> "Moon phases", 32, $$12.vertexBuffer());
         }
      }

      return var18;
   }

   private GpuBuffer buildStars() {
      RandomSource $$0 = RandomSource.create(10842L);
      float $$1 = 100.0F;

      GpuBuffer var19;
      try (ByteBufferBuilder $$2 = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 1500 * 4)) {
         BufferBuilder $$3 = new BufferBuilder($$2, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

         for(int $$4 = 0; $$4 < 1500; ++$$4) {
            float $$5 = $$0.nextFloat() * 2.0F - 1.0F;
            float $$6 = $$0.nextFloat() * 2.0F - 1.0F;
            float $$7 = $$0.nextFloat() * 2.0F - 1.0F;
            float $$8 = 0.15F + $$0.nextFloat() * 0.1F;
            float $$9 = Mth.lengthSquared($$5, $$6, $$7);
            if (!($$9 <= 0.010000001F) && !($$9 >= 1.0F)) {
               Vector3f $$10 = new Vector3f($$5, $$6, $$7).normalize(100.0F);
               float $$11 = (float)($$0.nextDouble() * (float) Math.PI * 2.0);
               Matrix3f $$12 = new Matrix3f().rotateTowards(new Vector3f($$10).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-$$11);
               $$3.addVertex(new Vector3f($$8, -$$8, 0.0F).mul($$12).add($$10));
               $$3.addVertex(new Vector3f($$8, $$8, 0.0F).mul($$12).add($$10));
               $$3.addVertex(new Vector3f(-$$8, $$8, 0.0F).mul($$12).add($$10));
               $$3.addVertex(new Vector3f(-$$8, -$$8, 0.0F).mul($$12).add($$10));
            }
         }

         try (MeshData $$13 = $$3.buildOrThrow()) {
            this.starIndexCount = $$13.drawState().indexCount();
            var19 = RenderSystem.getDevice().createBuffer(() -> "Stars vertex buffer", 40, $$13.vertexBuffer());
         }
      }

      return var19;
   }

   private void buildSkyDisc(VertexConsumer $$0, float $$1) {
      float $$2 = Math.signum($$1) * 512.0F;
      $$0.addVertex(0.0F, $$1, 0.0F);

      for(int $$3 = -180; $$3 <= 180; $$3 += 45) {
         $$0.addVertex($$2 * Mth.cos((float)$$3 * (float) (Math.PI / 180.0)), $$1, 512.0F * Mth.sin((float)$$3 * (float) (Math.PI / 180.0)));
      }
   }

   private static GpuBuffer buildEndSky() {
      GpuBuffer var10;
      try (ByteBufferBuilder $$0 = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
         BufferBuilder $$1 = new BufferBuilder($$0, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

         for(int $$2 = 0; $$2 < 6; ++$$2) {
            Matrix4f $$3 = new Matrix4f();
            switch($$2) {
               case 1:
                  $$3.rotationX((float) (Math.PI / 2));
                  break;
               case 2:
                  $$3.rotationX((float) (-Math.PI / 2));
                  break;
               case 3:
                  $$3.rotationX((float) Math.PI);
                  break;
               case 4:
                  $$3.rotationZ((float) (Math.PI / 2));
                  break;
               case 5:
                  $$3.rotationZ((float) (-Math.PI / 2));
            }

            $$1.addVertex($$3, -100.0F, -100.0F, -100.0F).setUv(0.0F, 0.0F).setColor(-14145496);
            $$1.addVertex($$3, -100.0F, -100.0F, 100.0F).setUv(0.0F, 16.0F).setColor(-14145496);
            $$1.addVertex($$3, 100.0F, -100.0F, 100.0F).setUv(16.0F, 16.0F).setColor(-14145496);
            $$1.addVertex($$3, 100.0F, -100.0F, -100.0F).setUv(16.0F, 0.0F).setColor(-14145496);
         }

         try (MeshData $$4 = $$1.buildOrThrow()) {
            var10 = RenderSystem.getDevice().createBuffer(() -> "End sky vertex buffer", 40, $$4.vertexBuffer());
         }
      }

      return var10;
   }

   private GpuBuffer buildEndFlashQuad() {
      GpuBuffer var5;
      try (ByteBufferBuilder $$0 = ByteBufferBuilder.exactlySized(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
         BufferBuilder $$1 = new BufferBuilder($$0, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         Matrix4f $$2 = new Matrix4f();
         $$1.addVertex($$2, -1.0F, 0.0F, -1.0F).setUv(0.0F, 0.0F);
         $$1.addVertex($$2, 1.0F, 0.0F, -1.0F).setUv(1.0F, 0.0F);
         $$1.addVertex($$2, 1.0F, 0.0F, 1.0F).setUv(1.0F, 1.0F);
         $$1.addVertex($$2, -1.0F, 0.0F, 1.0F).setUv(0.0F, 1.0F);

         try (MeshData $$3 = $$1.buildOrThrow()) {
            var5 = RenderSystem.getDevice().createBuffer(() -> "End flash quad", 32, $$3.vertexBuffer());
         }
      }

      return var5;
   }

   public void renderSkyDisc(float $$0, float $$1, float $$2) {
      GpuBufferSlice $$3 = RenderSystem.getDynamicUniforms()
         .writeTransform(RenderSystem.getModelViewMatrix(), new Vector4f($$0, $$1, $$2, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);
      GpuTextureView $$4 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
      GpuTextureView $$5 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();

      try (RenderPass $$6 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Sky disc", $$4, OptionalInt.empty(), $$5, OptionalDouble.empty())) {
         $$6.setPipeline(RenderPipelines.SKY);
         RenderSystem.bindDefaultUniforms($$6);
         $$6.setUniform("DynamicTransforms", $$3);
         $$6.setVertexBuffer(0, this.topSkyBuffer);
         $$6.draw(0, 10);
      }
   }

   public void extractRenderState(ClientLevel $$0, float $$1, Vec3 $$2, SkyRenderState $$3) {
      DimensionSpecialEffects $$4 = $$0.effects();
      $$3.skyType = $$4.skyType();
      if ($$3.skyType != DimensionSpecialEffects.SkyType.NONE) {
         if ($$3.skyType == DimensionSpecialEffects.SkyType.END) {
            EndFlashState $$5 = $$0.endFlashState();
            if ($$5 != null) {
               $$3.endFlashIntensity = $$5.getIntensity($$1);
               $$3.endFlashXAngle = $$5.getXAngle();
               $$3.endFlashYAngle = $$5.getYAngle();
            }
         } else {
            $$3.sunAngle = $$0.getSunAngle($$1);
            $$3.timeOfDay = $$0.getTimeOfDay($$1);
            $$3.rainBrightness = 1.0F - $$0.getRainLevel($$1);
            $$3.starBrightness = $$0.getStarBrightness($$1) * $$3.rainBrightness;
            $$3.sunriseAndSunsetColor = $$4.getSunriseOrSunsetColor($$3.timeOfDay);
            $$3.moonPhase = $$0.getMoonPhase();
            $$3.skyColor = $$0.getSkyColor($$2, $$1);
            $$3.shouldRenderDarkDisc = this.shouldRenderDarkDisc($$1, $$0);
            $$3.isSunriseOrSunset = $$4.isSunriseOrSunset($$3.timeOfDay);
         }
      }
   }

   private boolean shouldRenderDarkDisc(float $$0, ClientLevel $$1) {
      return Minecraft.getInstance().player.getEyePosition($$0).y - $$1.getLevelData().getHorizonHeight($$1) < 0.0;
   }

   public void renderDarkDisc() {
      Matrix4fStack $$0 = RenderSystem.getModelViewStack();
      $$0.pushMatrix();
      $$0.translate(0.0F, 12.0F, 0.0F);
      GpuBufferSlice $$1 = RenderSystem.getDynamicUniforms().writeTransform($$0, new Vector4f(0.0F, 0.0F, 0.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);
      GpuTextureView $$2 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
      GpuTextureView $$3 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();

      try (RenderPass $$4 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Sky dark", $$2, OptionalInt.empty(), $$3, OptionalDouble.empty())) {
         $$4.setPipeline(RenderPipelines.SKY);
         RenderSystem.bindDefaultUniforms($$4);
         $$4.setUniform("DynamicTransforms", $$1);
         $$4.setVertexBuffer(0, this.bottomSkyBuffer);
         $$4.draw(0, 10);
      }

      $$0.popMatrix();
   }

   public void renderSunMoonAndStars(PoseStack $$0, float $$1, int $$2, float $$3, float $$4) {
      $$0.pushPose();
      $$0.mulPose(Axis.YP.rotationDegrees(-90.0F));
      $$0.mulPose(Axis.XP.rotationDegrees($$1 * 360.0F));
      this.renderSun($$3, $$0);
      this.renderMoon($$2, $$3, $$0);
      if ($$4 > 0.0F) {
         this.renderStars($$4, $$0);
      }

      $$0.popPose();
   }

   private void renderSun(float $$0, PoseStack $$1) {
      if (this.sunTexture != null) {
         Matrix4fStack $$2 = RenderSystem.getModelViewStack();
         $$2.pushMatrix();
         $$2.mul($$1.last().pose());
         $$2.translate(0.0F, 100.0F, 0.0F);
         $$2.scale(30.0F, 1.0F, 30.0F);
         GpuBufferSlice $$3 = RenderSystem.getDynamicUniforms().writeTransform($$2, new Vector4f(1.0F, 1.0F, 1.0F, $$0), new Vector3f(), new Matrix4f(), 0.0F);
         GpuTextureView $$4 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
         GpuTextureView $$5 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
         GpuBuffer $$6 = this.quadIndices.getBuffer(6);

         try (RenderPass $$7 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "Sky sun", $$4, OptionalInt.empty(), $$5, OptionalDouble.empty())) {
            $$7.setPipeline(RenderPipelines.CELESTIAL);
            RenderSystem.bindDefaultUniforms($$7);
            $$7.setUniform("DynamicTransforms", $$3);
            $$7.bindSampler("Sampler0", this.sunTexture.getTextureView());
            $$7.setVertexBuffer(0, this.sunBuffer);
            $$7.setIndexBuffer($$6, this.quadIndices.type());
            $$7.drawIndexed(0, 0, 6, 1);
         }

         $$2.popMatrix();
      }
   }

   private void renderMoon(int $$0, float $$1, PoseStack $$2) {
      if (this.moonTexture != null) {
         int $$3 = $$0 & 7;
         int $$4 = $$3 * 4;
         Matrix4fStack $$5 = RenderSystem.getModelViewStack();
         $$5.pushMatrix();
         $$5.mul($$2.last().pose());
         $$5.translate(0.0F, -100.0F, 0.0F);
         $$5.scale(20.0F, 1.0F, 20.0F);
         GpuBufferSlice $$6 = RenderSystem.getDynamicUniforms().writeTransform($$5, new Vector4f(1.0F, 1.0F, 1.0F, $$1), new Vector3f(), new Matrix4f(), 0.0F);
         GpuTextureView $$7 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
         GpuTextureView $$8 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
         GpuBuffer $$9 = this.quadIndices.getBuffer(6);

         try (RenderPass $$10 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "Sky moon", $$7, OptionalInt.empty(), $$8, OptionalDouble.empty())) {
            $$10.setPipeline(RenderPipelines.CELESTIAL);
            RenderSystem.bindDefaultUniforms($$10);
            $$10.setUniform("DynamicTransforms", $$6);
            $$10.bindSampler("Sampler0", this.moonTexture.getTextureView());
            $$10.setVertexBuffer(0, this.moonBuffer);
            $$10.setIndexBuffer($$9, this.quadIndices.type());
            $$10.drawIndexed($$4, 0, 6, 1);
         }

         $$5.popMatrix();
      }
   }

   private void renderStars(float $$0, PoseStack $$1) {
      Matrix4fStack $$2 = RenderSystem.getModelViewStack();
      $$2.pushMatrix();
      $$2.mul($$1.last().pose());
      RenderPipeline $$3 = RenderPipelines.STARS;
      GpuTextureView $$4 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
      GpuTextureView $$5 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
      GpuBuffer $$6 = this.starIndices.getBuffer(this.starIndexCount);
      GpuBufferSlice $$7 = RenderSystem.getDynamicUniforms().writeTransform($$2, new Vector4f($$0, $$0, $$0, $$0), new Vector3f(), new Matrix4f(), 0.0F);

      try (RenderPass $$8 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Stars", $$4, OptionalInt.empty(), $$5, OptionalDouble.empty())) {
         $$8.setPipeline($$3);
         RenderSystem.bindDefaultUniforms($$8);
         $$8.setUniform("DynamicTransforms", $$7);
         $$8.setVertexBuffer(0, this.starBuffer);
         $$8.setIndexBuffer($$6, this.starIndices.type());
         $$8.drawIndexed(0, 0, this.starIndexCount, 1);
      }

      $$2.popMatrix();
   }

   public void renderSunriseAndSunset(PoseStack $$0, float $$1, int $$2) {
      float $$3 = ARGB.alphaFloat($$2);
      if (!($$3 <= 0.001F)) {
         float $$4 = ARGB.redFloat($$2);
         float $$5 = ARGB.greenFloat($$2);
         float $$6 = ARGB.blueFloat($$2);
         $$0.pushPose();
         $$0.mulPose(Axis.XP.rotationDegrees(90.0F));
         float $$7 = Mth.sin($$1) < 0.0F ? 180.0F : 0.0F;
         $$0.mulPose(Axis.ZP.rotationDegrees($$7 + 90.0F));
         Matrix4fStack $$8 = RenderSystem.getModelViewStack();
         $$8.pushMatrix();
         $$8.mul($$0.last().pose());
         $$8.scale(1.0F, 1.0F, $$3);
         GpuBufferSlice $$9 = RenderSystem.getDynamicUniforms().writeTransform($$8, new Vector4f($$4, $$5, $$6, $$3), new Vector3f(), new Matrix4f(), 0.0F);
         GpuTextureView $$10 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
         GpuTextureView $$11 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();

         try (RenderPass $$12 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "Sunrise sunset", $$10, OptionalInt.empty(), $$11, OptionalDouble.empty())) {
            $$12.setPipeline(RenderPipelines.SUNRISE_SUNSET);
            RenderSystem.bindDefaultUniforms($$12);
            $$12.setUniform("DynamicTransforms", $$9);
            $$12.setVertexBuffer(0, this.sunriseBuffer);
            $$12.draw(0, 18);
         }

         $$8.popMatrix();
         $$0.popPose();
      }
   }

   public void renderEndSky() {
      if (this.endSkyTexture != null) {
         RenderSystem.AutoStorageIndexBuffer $$0 = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
         GpuBuffer $$1 = $$0.getBuffer(36);
         GpuTextureView $$2 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
         GpuTextureView $$3 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
         GpuBufferSlice $$4 = RenderSystem.getDynamicUniforms()
            .writeTransform(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);

         try (RenderPass $$5 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "End sky", $$2, OptionalInt.empty(), $$3, OptionalDouble.empty())) {
            $$5.setPipeline(RenderPipelines.END_SKY);
            RenderSystem.bindDefaultUniforms($$5);
            $$5.setUniform("DynamicTransforms", $$4);
            $$5.bindSampler("Sampler0", this.endSkyTexture.getTextureView());
            $$5.setVertexBuffer(0, this.endSkyBuffer);
            $$5.setIndexBuffer($$1, $$0.type());
            $$5.drawIndexed(0, 0, 36, 1);
         }
      }
   }

   public void renderEndFlash(PoseStack $$0, float $$1, float $$2, float $$3) {
      if (this.endFlashTexture != null) {
         $$0.mulPose(Axis.YP.rotationDegrees(180.0F - $$3));
         $$0.mulPose(Axis.XP.rotationDegrees(-90.0F - $$2));
         Matrix4fStack $$4 = RenderSystem.getModelViewStack();
         $$4.pushMatrix();
         $$4.mul($$0.last().pose());
         $$4.translate(0.0F, 100.0F, 0.0F);
         $$4.scale(60.0F, 1.0F, 60.0F);
         GpuBufferSlice $$5 = RenderSystem.getDynamicUniforms().writeTransform($$4, new Vector4f($$1, $$1, $$1, $$1), new Vector3f(), new Matrix4f(), 0.0F);
         GpuTextureView $$6 = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
         GpuTextureView $$7 = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();
         GpuBuffer $$8 = this.quadIndices.getBuffer(6);

         try (RenderPass $$9 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "End flash", $$6, OptionalInt.empty(), $$7, OptionalDouble.empty())) {
            $$9.setPipeline(RenderPipelines.CELESTIAL);
            RenderSystem.bindDefaultUniforms($$9);
            $$9.setUniform("DynamicTransforms", $$5);
            $$9.bindSampler("Sampler0", this.endFlashTexture.getTextureView());
            $$9.setVertexBuffer(0, this.endFlashBuffer);
            $$9.setIndexBuffer($$8, this.quadIndices.type());
            $$9.drawIndexed(0, 0, 6, 1);
         }

         $$4.popMatrix();
      }
   }

   public void close() {
      this.sunBuffer.close();
      this.moonBuffer.close();
      this.starBuffer.close();
      this.topSkyBuffer.close();
      this.bottomSkyBuffer.close();
      this.endSkyBuffer.close();
      this.sunriseBuffer.close();
      this.endFlashBuffer.close();
   }
}
