package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class BreakingItemParticle extends SingleQuadParticle {
   private final float uo;
   private final float vo;

   BreakingItemParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      this($$0, $$1, $$2, $$3, $$7);
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += $$4;
      this.yd += $$5;
      this.zd += $$6;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TERRAIN;
   }

   protected BreakingItemParticle(ClientLevel $$0, double $$1, double $$2, double $$3, TextureAtlasSprite $$4) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$4);
      this.gravity = 1.0F;
      this.quadSize /= 2.0F;
      this.uo = this.random.nextFloat() * 3.0F;
      this.vo = this.random.nextFloat() * 3.0F;
   }

   @Override
   protected float getU0() {
      return this.sprite.getU((this.uo + 1.0F) / 4.0F);
   }

   @Override
   protected float getU1() {
      return this.sprite.getU(this.uo / 4.0F);
   }

   @Override
   protected float getV0() {
      return this.sprite.getV(this.vo / 4.0F);
   }

   @Override
   protected float getV1() {
      return this.sprite.getV((this.vo + 1.0F) / 4.0F);
   }

   public static class CobwebProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new BreakingItemParticle($$1, $$2, $$3, $$4, this.getSprite(new ItemStack(Items.COBWEB), $$1, $$8));
      }
   }

   public abstract static class ItemParticleProvider<T extends ParticleOptions> implements ParticleProvider<T> {
      private final ItemStackRenderState scratchRenderState = new ItemStackRenderState();

      protected TextureAtlasSprite getSprite(ItemStack $$0, ClientLevel $$1, RandomSource $$2) {
         Minecraft.getInstance().getItemModelResolver().updateForTopItem(this.scratchRenderState, $$0, ItemDisplayContext.GROUND, $$1, null, 0);
         TextureAtlasSprite $$3 = this.scratchRenderState.pickParticleIcon($$2);
         return $$3 != null ? $$3 : Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).missingSprite();
      }
   }

   public static class Provider extends BreakingItemParticle.ItemParticleProvider<ItemParticleOption> {
      public Particle createParticle(
         ItemParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new BreakingItemParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.getSprite($$0.getItem(), $$1, $$8));
      }
   }

   public static class SlimeProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new BreakingItemParticle($$1, $$2, $$3, $$4, this.getSprite(new ItemStack(Items.SLIME_BALL), $$1, $$8));
      }
   }

   public static class SnowballProvider extends BreakingItemParticle.ItemParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new BreakingItemParticle($$1, $$2, $$3, $$4, this.getSprite(new ItemStack(Items.SNOWBALL), $$1, $$8));
      }
   }
}
