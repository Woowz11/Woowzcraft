package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3f;

public class LightTexture implements AutoCloseable {
   public static final int FULL_BRIGHT = 15728880;
   public static final int FULL_SKY = 15728640;
   public static final int FULL_BLOCK = 240;
   private static final int TEXTURE_SIZE = 16;
   private static final int LIGHTMAP_UBO_SIZE = new Std140SizeCalculator()
      .putFloat()
      .putFloat()
      .putFloat()
      .putFloat()
      .putFloat()
      .putFloat()
      .putFloat()
      .putVec3()
      .putVec3()
      .get();
   private static final Vector3f END_FLASH_SKY_LIGHT_COLOR = new Vector3f(0.9F, 0.5F, 1.0F);
   private final GpuTexture texture;
   private final GpuTextureView textureView;
   private boolean updateLightTexture;
   private float blockLightRedFlicker;
   private final GameRenderer renderer;
   private final Minecraft minecraft;
   private final MappableRingBuffer ubo;

   public LightTexture(GameRenderer $$0, Minecraft $$1) {
      this.renderer = $$0;
      this.minecraft = $$1;
      GpuDevice $$2 = RenderSystem.getDevice();
      this.texture = $$2.createTexture("Light Texture", 12, TextureFormat.RGBA8, 16, 16, 1, 1);
      this.texture.setTextureFilter(FilterMode.LINEAR, false);
      this.textureView = $$2.createTextureView(this.texture);
      $$2.createCommandEncoder().clearColorTexture(this.texture, -1);
      this.ubo = new MappableRingBuffer(() -> "Lightmap UBO", 130, LIGHTMAP_UBO_SIZE);
   }

   public GpuTextureView getTextureView() {
      return this.textureView;
   }

   public void close() {
      this.texture.close();
      this.textureView.close();
      this.ubo.close();
   }

   public void tick() {
      this.blockLightRedFlicker += (float)((Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
      this.blockLightRedFlicker *= 0.9F;
      this.updateLightTexture = true;
   }

   public void turnOffLightLayer() {
      RenderSystem.setShaderTexture(2, null);
   }

   public void turnOnLightLayer() {
      RenderSystem.setShaderTexture(2, this.textureView);
   }

   private float calculateDarknessScale(LivingEntity $$0, float $$1, float $$2) {
      float $$3 = 0.45F * $$1;
      return Math.max(0.0F, Mth.cos(((float)$$0.tickCount - $$2) * (float) Math.PI * 0.025F) * $$3);
   }

   public void updateLightTexture(float $$0) {
      if (this.updateLightTexture) {
         this.updateLightTexture = false;
         ProfilerFiller $$1 = Profiler.get();
         $$1.push("lightTex");
         ClientLevel $$2 = this.minecraft.level;
         if ($$2 != null) {
            float $$3 = $$2.getSkyDarken(1.0F);
            float $$7;
            Vector3f $$4;
            if ($$2.effects().hasEndFlashes()) {
               $$4 = new Vector3f(0.99F, 1.12F, 1.0F);
               EndFlashState $$5 = $$2.endFlashState();
               if ($$5 != null && !this.minecraft.options.hideLightningFlash().get()) {
                  float $$6 = $$5.getIntensity($$0);
                  if (this.minecraft.gui.getBossOverlay().shouldCreateWorldFog()) {
                     $$7 = $$6 / 3.0F;
                  } else {
                     $$7 = $$6;
                  }
               } else {
                  $$7 = 0.0F;
               }
            } else {
               $$4 = new Vector3f(1.0F, 1.0F, 1.0F);
               if ($$2.getSkyFlashTime() > 0) {
                  $$7 = 1.0F;
               } else {
                  $$7 = $$3 * 0.95F + 0.05F;
               }
            }

            float $$13 = ((Double)this.minecraft.options.darknessEffectScale().get()).floatValue();
            float $$14 = this.minecraft.player.getEffectBlendFactor(MobEffects.DARKNESS, $$0) * $$13;
            float $$15 = this.calculateDarknessScale(this.minecraft.player, $$14, $$0) * $$13;
            float $$16 = this.minecraft.player.getWaterVision();
            float $$17;
            if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
               $$17 = GameRenderer.getNightVisionScale(this.minecraft.player, $$0);
            } else if ($$16 > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
               $$17 = $$16;
            } else {
               $$17 = 0.0F;
            }

            Vector3f $$20;
            if ($$2.effects().hasEndFlashes()) {
               $$20 = END_FLASH_SKY_LIGHT_COLOR;
            } else {
               $$20 = new Vector3f($$3, $$3, 1.0F).lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
            }

            float $$22 = this.blockLightRedFlicker + 1.5F;
            float $$23 = $$2.dimensionType().ambientLight();
            float $$24 = ((Double)this.minecraft.options.gamma().get()).floatValue();
            CommandEncoder $$25 = RenderSystem.getDevice().createCommandEncoder();

            try (GpuBuffer.MappedView $$26 = $$25.mapBuffer(this.ubo.currentBuffer(), false, true)) {
               Std140Builder.intoBuffer($$26.data())
                  .putFloat($$23)
                  .putFloat($$7)
                  .putFloat($$22)
                  .putFloat($$17)
                  .putFloat($$15)
                  .putFloat(this.renderer.getDarkenWorldAmount($$0))
                  .putFloat(Math.max(0.0F, $$24 - $$14))
                  .putVec3($$20)
                  .putVec3($$4);
            }

            try (RenderPass $$27 = $$25.createRenderPass(() -> "Update light", this.textureView, OptionalInt.empty())) {
               $$27.setPipeline(RenderPipelines.LIGHTMAP);
               RenderSystem.bindDefaultUniforms($$27);
               $$27.setUniform("LightmapInfo", this.ubo.currentBuffer());
               $$27.draw(0, 3);
            }

            this.ubo.rotate();
            $$1.pop();
         }
      }
   }

   public static float getBrightness(DimensionType $$0, int $$1) {
      return getBrightness($$0.ambientLight(), $$1);
   }

   public static float getBrightness(float $$0, int $$1) {
      float $$2 = (float)$$1 / 15.0F;
      float $$3 = $$2 / (4.0F - 3.0F * $$2);
      return Mth.lerp($$0, $$3, 1.0F);
   }

   public static int pack(int $$0, int $$1) {
      return $$0 << 4 | $$1 << 20;
   }

   public static int block(int $$0) {
      return $$0 >>> 4 & 15;
   }

   public static int sky(int $$0) {
      return $$0 >>> 20 & 15;
   }

   public static int lightCoordsWithEmission(int $$0, int $$1) {
      if ($$1 == 0) {
         return $$0;
      } else {
         int $$2 = Math.max(sky($$0), $$1);
         int $$3 = Math.max(block($$0), $$1);
         return pack($$3, $$2);
      }
   }
}
