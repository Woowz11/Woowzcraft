package net.minecraft.client.particle;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public abstract class SingleQuadParticle extends Particle {
   protected float quadSize;
   protected float rCol = 1.0F;
   protected float gCol = 1.0F;
   protected float bCol = 1.0F;
   protected float alpha = 1.0F;
   protected float roll;
   protected float oRoll;
   protected TextureAtlasSprite sprite;

   protected SingleQuadParticle(ClientLevel $$0, double $$1, double $$2, double $$3, TextureAtlasSprite $$4) {
      super($$0, $$1, $$2, $$3);
      this.sprite = $$4;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
   }

   protected SingleQuadParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      this.sprite = $$7;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
   }

   public SingleQuadParticle.FacingCameraMode getFacingCameraMode() {
      return SingleQuadParticle.FacingCameraMode.LOOKAT_XYZ;
   }

   public void extract(QuadParticleRenderState $$0, Camera $$1, float $$2) {
      Quaternionf $$3 = new Quaternionf();
      this.getFacingCameraMode().setRotation($$3, $$1, $$2);
      if (this.roll != 0.0F) {
         $$3.rotateZ(Mth.lerp($$2, this.oRoll, this.roll));
      }

      this.extractRotatedQuad($$0, $$1, $$3, $$2);
   }

   protected void extractRotatedQuad(QuadParticleRenderState $$0, Camera $$1, Quaternionf $$2, float $$3) {
      Vec3 $$4 = $$1.getPosition();
      float $$5 = (float)(Mth.lerp((double)$$3, this.xo, this.x) - $$4.x());
      float $$6 = (float)(Mth.lerp((double)$$3, this.yo, this.y) - $$4.y());
      float $$7 = (float)(Mth.lerp((double)$$3, this.zo, this.z) - $$4.z());
      this.extractRotatedQuad($$0, $$2, $$5, $$6, $$7, $$3);
   }

   protected void extractRotatedQuad(QuadParticleRenderState $$0, Quaternionf $$1, float $$2, float $$3, float $$4, float $$5) {
      $$0.add(
         this.getLayer(),
         $$2,
         $$3,
         $$4,
         $$1.x,
         $$1.y,
         $$1.z,
         $$1.w,
         this.getQuadSize($$5),
         this.getU0(),
         this.getU1(),
         this.getV0(),
         this.getV1(),
         ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol),
         this.getLightColor($$5)
      );
   }

   public float getQuadSize(float $$0) {
      return this.quadSize;
   }

   @Override
   public Particle scale(float $$0) {
      this.quadSize *= $$0;
      return super.scale($$0);
   }

   @Override
   public ParticleRenderType getGroup() {
      return ParticleRenderType.SINGLE_QUADS;
   }

   public void setSpriteFromAge(SpriteSet $$0) {
      if (!this.removed) {
         this.setSprite($$0.get(this.age, this.lifetime));
      }
   }

   protected void setSprite(TextureAtlasSprite $$0) {
      this.sprite = $$0;
   }

   protected float getU0() {
      return this.sprite.getU0();
   }

   protected float getU1() {
      return this.sprite.getU1();
   }

   protected float getV0() {
      return this.sprite.getV0();
   }

   protected float getV1() {
      return this.sprite.getV1();
   }

   protected abstract SingleQuadParticle.Layer getLayer();

   public void setColor(float $$0, float $$1, float $$2) {
      this.rCol = $$0;
      this.gCol = $$1;
      this.bCol = $$2;
   }

   protected void setAlpha(float $$0) {
      this.alpha = $$0;
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName()
         + ", Pos ("
         + this.x
         + ","
         + this.y
         + ","
         + this.z
         + "), RGBA ("
         + this.rCol
         + ","
         + this.gCol
         + ","
         + this.bCol
         + ","
         + this.alpha
         + "), Age "
         + this.age;
   }

   public interface FacingCameraMode {
      SingleQuadParticle.FacingCameraMode LOOKAT_XYZ = ($$0, $$1, $$2) -> $$0.set($$1.rotation());
      SingleQuadParticle.FacingCameraMode LOOKAT_Y = ($$0, $$1, $$2) -> $$0.set(0.0F, $$1.rotation().y, 0.0F, $$1.rotation().w);

      void setRotation(Quaternionf var1, Camera var2, float var3);
   }

   public static record Layer(boolean translucent, ResourceLocation textureAtlasLocation, RenderPipeline pipeline) {
      public static final SingleQuadParticle.Layer TERRAIN = new SingleQuadParticle.Layer(
         true, TextureAtlas.LOCATION_BLOCKS, RenderPipelines.TRANSLUCENT_PARTICLE
      );
      public static final SingleQuadParticle.Layer OPAQUE = new SingleQuadParticle.Layer(
         false, TextureAtlas.LOCATION_PARTICLES, RenderPipelines.OPAQUE_PARTICLE
      );
      public static final SingleQuadParticle.Layer TRANSLUCENT = new SingleQuadParticle.Layer(
         true, TextureAtlas.LOCATION_PARTICLES, RenderPipelines.TRANSLUCENT_PARTICLE
      );
   }
}
