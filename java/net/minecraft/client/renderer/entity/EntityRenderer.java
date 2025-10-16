package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HitboxRenderState;
import net.minecraft.client.renderer.entity.state.HitboxesRenderState;
import net.minecraft.client.renderer.entity.state.ServerHitboxesRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartBehavior;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> {
   private static final float SHADOW_POWER_FALLOFF_Y = 0.5F;
   private static final float MAX_SHADOW_RADIUS = 32.0F;
   public static final float NAMETAG_SCALE = 0.025F;
   protected final EntityRenderDispatcher entityRenderDispatcher;
   private final Font font;
   protected float shadowRadius;
   protected float shadowStrength = 1.0F;

   protected EntityRenderer(EntityRendererProvider.Context $$0) {
      this.entityRenderDispatcher = $$0.getEntityRenderDispatcher();
      this.font = $$0.getFont();
   }

   public final int getPackedLightCoords(T $$0, float $$1) {
      BlockPos $$2 = BlockPos.containing($$0.getLightProbePosition($$1));
      return LightTexture.pack(this.getBlockLightLevel($$0, $$2), this.getSkyLightLevel($$0, $$2));
   }

   protected int getSkyLightLevel(T $$0, BlockPos $$1) {
      return $$0.level().getBrightness(LightLayer.SKY, $$1);
   }

   protected int getBlockLightLevel(T $$0, BlockPos $$1) {
      return $$0.isOnFire() ? 15 : $$0.level().getBrightness(LightLayer.BLOCK, $$1);
   }

   public boolean shouldRender(T $$0, Frustum $$1, double $$2, double $$3, double $$4) {
      if (!$$0.shouldRender($$2, $$3, $$4)) {
         return false;
      } else if (!this.affectedByCulling($$0)) {
         return true;
      } else {
         AABB $$5 = this.getBoundingBoxForCulling($$0).inflate(0.5);
         if ($$5.hasNaN() || $$5.getSize() == 0.0) {
            $$5 = new AABB($$0.getX() - 2.0, $$0.getY() - 2.0, $$0.getZ() - 2.0, $$0.getX() + 2.0, $$0.getY() + 2.0, $$0.getZ() + 2.0);
         }

         if ($$1.isVisible($$5)) {
            return true;
         } else {
            if ($$0 instanceof Leashable $$6) {
               Entity $$7 = $$6.getLeashHolder();
               if ($$7 != null) {
                  AABB $$8 = this.entityRenderDispatcher.getRenderer($$7).getBoundingBoxForCulling($$7);
                  return $$1.isVisible($$8) || $$1.isVisible($$5.minmax($$8));
               }
            }

            return false;
         }
      }
   }

   protected AABB getBoundingBoxForCulling(T $$0) {
      return $$0.getBoundingBox();
   }

   protected boolean affectedByCulling(T $$0) {
      return true;
   }

   public Vec3 getRenderOffset(S $$0) {
      return $$0.passengerOffset != null ? $$0.passengerOffset : Vec3.ZERO;
   }

   public void submit(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.leashStates != null) {
         for(EntityRenderState.LeashState $$4 : $$0.leashStates) {
            $$2.submitLeash($$1, $$4);
         }
      }

      this.submitNameTag($$0, $$1, $$2, $$3);
   }

   protected boolean shouldShowName(T $$0, double $$1) {
      return $$0.shouldShowName() || $$0.hasCustomName() && $$0 == this.entityRenderDispatcher.crosshairPickEntity;
   }

   public Font getFont() {
      return this.font;
   }

   protected void submitNameTag(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.nameTag != null) {
         $$2.submitNameTag($$1, $$0.nameTagAttachment, 0, $$0.nameTag, !$$0.isDiscrete, $$0.lightCoords, $$0.distanceToCameraSq, $$3);
      }
   }

   @Nullable
   protected Component getNameTag(T $$0) {
      return $$0.getDisplayName();
   }

   protected float getShadowRadius(S $$0) {
      return this.shadowRadius;
   }

   protected float getShadowStrength(S $$0) {
      return this.shadowStrength;
   }

   public abstract S createRenderState();

   public final S createRenderState(T $$0, float $$1) {
      S $$2 = this.createRenderState();
      this.extractRenderState($$0, $$2, $$1);
      this.finalizeRenderState($$0, $$2);
      return $$2;
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      label97: {
         $$1.entityType = $$0.getType();
         $$1.x = Mth.lerp((double)$$2, $$0.xOld, $$0.getX());
         $$1.y = Mth.lerp((double)$$2, $$0.yOld, $$0.getY());
         $$1.z = Mth.lerp((double)$$2, $$0.zOld, $$0.getZ());
         $$1.isInvisible = $$0.isInvisible();
         $$1.ageInTicks = (float)$$0.tickCount + $$2;
         $$1.boundingBoxWidth = $$0.getBbWidth();
         $$1.boundingBoxHeight = $$0.getBbHeight();
         $$1.eyeHeight = $$0.getEyeHeight();
         if ($$0.isPassenger()) {
            Entity $$32 = $$0.getVehicle();
            if ($$32 instanceof AbstractMinecart $$3) {
               MinecartBehavior var27 = $$3.getBehavior();
               if (var27 instanceof NewMinecartBehavior $$4 && $$4.cartHasPosRotLerp()) {
                  double $$5 = Mth.lerp((double)$$2, $$3.xOld, $$3.getX());
                  double $$6 = Mth.lerp((double)$$2, $$3.yOld, $$3.getY());
                  double $$7 = Mth.lerp((double)$$2, $$3.zOld, $$3.getZ());
                  $$1.passengerOffset = $$4.getCartLerpPosition($$2).subtract(new Vec3($$5, $$6, $$7));
                  break label97;
               }
            }
         }

         $$1.passengerOffset = null;
      }

      if (this.entityRenderDispatcher.camera != null) {
         $$1.distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr($$0);
         boolean $$8 = $$1.distanceToCameraSq < 4096.0 && this.shouldShowName($$0, $$1.distanceToCameraSq);
         if ($$8) {
            $$1.nameTag = this.getNameTag($$0);
            $$1.nameTagAttachment = $$0.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, $$0.getYRot($$2));
         } else {
            $$1.nameTag = null;
         }
      }

      label83: {
         $$1.isDiscrete = $$0.isDiscrete();
         Level $$9 = $$0.level();
         if ($$0 instanceof Leashable $$10) {
            Entity $$12 = $$10.getLeashHolder();
            if ($$12 instanceof Entity) {
               float $$12x = $$0.getPreciseBodyRotation($$2) * (float) (Math.PI / 180.0);
               Vec3 $$13 = $$10.getLeashOffset($$2);
               BlockPos $$14 = BlockPos.containing($$0.getEyePosition($$2));
               BlockPos $$15 = BlockPos.containing($$12.getEyePosition($$2));
               int $$16 = this.getBlockLightLevel($$0, $$14);
               int $$17 = this.entityRenderDispatcher.getRenderer($$12).getBlockLightLevel($$12, $$15);
               int $$18 = $$9.getBrightness(LightLayer.SKY, $$14);
               int $$19 = $$9.getBrightness(LightLayer.SKY, $$15);
               boolean $$20 = $$12.supportQuadLeashAsHolder() && $$10.supportQuadLeash();
               int $$21 = $$20 ? 4 : 1;
               if ($$1.leashStates == null || $$1.leashStates.size() != $$21) {
                  $$1.leashStates = new ArrayList($$21);

                  for(int $$22 = 0; $$22 < $$21; ++$$22) {
                     $$1.leashStates.add(new EntityRenderState.LeashState());
                  }
               }

               if ($$20) {
                  float $$23 = $$12.getPreciseBodyRotation($$2) * (float) (Math.PI / 180.0);
                  Vec3 $$24 = $$12.getPosition($$2);
                  Vec3[] $$25 = $$10.getQuadLeashOffsets();
                  Vec3[] $$26 = $$12.getQuadLeashHolderOffsets();
                  int $$27 = 0;

                  while(true) {
                     if ($$27 >= $$21) {
                        break label83;
                     }

                     EntityRenderState.LeashState $$28 = (EntityRenderState.LeashState)$$1.leashStates.get($$27);
                     $$28.offset = $$25[$$27].yRot(-$$12x);
                     $$28.start = $$0.getPosition($$2).add($$28.offset);
                     $$28.end = $$24.add($$26[$$27].yRot(-$$23));
                     $$28.startBlockLight = $$16;
                     $$28.endBlockLight = $$17;
                     $$28.startSkyLight = $$18;
                     $$28.endSkyLight = $$19;
                     $$28.slack = false;
                     ++$$27;
                  }
               } else {
                  Vec3 $$29 = $$13.yRot(-$$12x);
                  EntityRenderState.LeashState $$30 = (EntityRenderState.LeashState)$$1.leashStates.getFirst();
                  $$30.offset = $$29;
                  $$30.start = $$0.getPosition($$2).add($$29);
                  $$30.end = $$12.getRopeHoldPosition($$2);
                  $$30.startBlockLight = $$16;
                  $$30.endBlockLight = $$17;
                  $$30.startSkyLight = $$18;
                  $$30.endSkyLight = $$19;
                  break label83;
               }
            }
         }

         $$1.leashStates = null;
      }

      $$1.displayFireAnimation = $$0.displayFireAnimation();
      Minecraft $$31 = Minecraft.getInstance();
      boolean $$32 = $$31.shouldEntityAppearGlowing($$0);
      $$1.outlineColor = $$32 ? ARGB.opaque($$0.getTeamColor()) : 0;
      if ($$31.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES) && !$$1.isInvisible && !$$31.showOnlyReducedInfo()) {
         this.extractHitboxes($$0, $$1, $$2);
      } else {
         $$1.hitboxesRenderState = null;
         $$1.serverHitboxesRenderState = null;
      }

      $$1.lightCoords = this.getPackedLightCoords($$0, $$2);
   }

   protected void finalizeRenderState(T $$0, S $$1) {
      Minecraft $$2 = Minecraft.getInstance();
      Level $$3 = $$0.level();
      this.extractShadow($$1, $$2, $$3);
   }

   private void extractShadow(S $$0, Minecraft $$1, Level $$2) {
      $$0.shadowPieces.clear();
      if ($$1.options.entityShadows().get() && !$$0.isInvisible) {
         float $$3 = Math.min(this.getShadowRadius($$0), 32.0F);
         $$0.shadowRadius = $$3;
         if ($$3 > 0.0F) {
            double $$4 = $$0.distanceToCameraSq;
            float $$5 = (float)((1.0 - $$4 / 256.0) * (double)this.getShadowStrength($$0));
            if ($$5 > 0.0F) {
               int $$6 = Mth.floor($$0.x - (double)$$3);
               int $$7 = Mth.floor($$0.x + (double)$$3);
               int $$8 = Mth.floor($$0.z - (double)$$3);
               int $$9 = Mth.floor($$0.z + (double)$$3);
               float $$10 = Math.min($$5 / 0.5F - 1.0F, $$3);
               int $$11 = Mth.floor($$0.y - (double)$$10);
               int $$12 = Mth.floor($$0.y);
               BlockPos.MutableBlockPos $$13 = new BlockPos.MutableBlockPos();

               for(int $$14 = $$8; $$14 <= $$9; ++$$14) {
                  for(int $$15 = $$6; $$15 <= $$7; ++$$15) {
                     $$13.set($$15, 0, $$14);
                     ChunkAccess $$16 = $$2.getChunk($$13);

                     for(int $$17 = $$11; $$17 <= $$12; ++$$17) {
                        $$13.setY($$17);
                        this.extractShadowPiece($$0, $$2, $$5, $$13, $$16);
                     }
                  }
               }
            }
         }
      } else {
         $$0.shadowRadius = 0.0F;
      }
   }

   private void extractShadowPiece(S $$0, Level $$1, float $$2, BlockPos.MutableBlockPos $$3, ChunkAccess $$4) {
      float $$5 = $$2 - (float)($$0.y - (double)$$3.getY()) * 0.5F;
      BlockPos $$6 = $$3.below();
      BlockState $$7 = $$4.getBlockState($$6);
      if ($$7.getRenderShape() != RenderShape.INVISIBLE) {
         int $$8 = $$1.getMaxLocalRawBrightness($$3);
         if ($$8 > 3) {
            if ($$7.isCollisionShapeFullBlock($$4, $$6)) {
               VoxelShape $$9 = $$7.getShape($$4, $$6);
               if (!$$9.isEmpty()) {
                  float $$10 = Mth.clamp($$5 * 0.5F * LightTexture.getBrightness($$1.dimensionType(), $$8), 0.0F, 1.0F);
                  float $$11 = (float)((double)$$3.getX() - $$0.x);
                  float $$12 = (float)((double)$$3.getY() - $$0.y);
                  float $$13 = (float)((double)$$3.getZ() - $$0.z);
                  $$0.shadowPieces.add(new EntityRenderState.ShadowPiece($$11, $$12, $$13, $$9, $$10));
               }
            }
         }
      }
   }

   private void extractHitboxes(T $$0, S $$1, float $$2) {
      $$1.hitboxesRenderState = this.extractHitboxes($$0, $$2, false);
      if (SharedConstants.DEBUG_SHOW_LOCAL_SERVER_ENTITY_HIT_BOXES) {
         Entity $$3 = getServerSideEntity($$0);
         if ($$3 != null) {
            Vec3 $$4 = $$3.getDeltaMovement();
            $$1.serverHitboxesRenderState = new ServerHitboxesRenderState(
               false, $$3.getX(), $$3.getY(), $$3.getZ(), $$4.x, $$4.y, $$4.z, $$3.getEyeHeight(), this.extractHitboxes((T)$$3, 1.0F, true)
            );
         } else {
            $$1.serverHitboxesRenderState = new ServerHitboxesRenderState(true);
         }
      } else {
         $$1.serverHitboxesRenderState = null;
      }
   }

   private HitboxesRenderState extractHitboxes(T $$0, float $$1, boolean $$2) {
      Builder<HitboxRenderState> $$3 = new Builder();
      AABB $$4 = $$0.getBoundingBox();
      HitboxRenderState $$5;
      if ($$2) {
         $$5 = new HitboxRenderState(
            $$4.minX - $$0.getX(),
            $$4.minY - $$0.getY(),
            $$4.minZ - $$0.getZ(),
            $$4.maxX - $$0.getX(),
            $$4.maxY - $$0.getY(),
            $$4.maxZ - $$0.getZ(),
            0.0F,
            1.0F,
            0.0F
         );
      } else {
         $$5 = new HitboxRenderState(
            $$4.minX - $$0.getX(),
            $$4.minY - $$0.getY(),
            $$4.minZ - $$0.getZ(),
            $$4.maxX - $$0.getX(),
            $$4.maxY - $$0.getY(),
            $$4.maxZ - $$0.getZ(),
            1.0F,
            1.0F,
            1.0F
         );
      }

      $$3.add($$5);
      Entity $$7 = $$0.getVehicle();
      if ($$7 != null) {
         float $$8 = Math.min($$7.getBbWidth(), $$0.getBbWidth()) / 2.0F;
         float $$9 = 0.0625F;
         Vec3 $$10 = $$7.getPassengerRidingPosition($$0).subtract($$0.position());
         HitboxRenderState $$11 = new HitboxRenderState(
            $$10.x - (double)$$8, $$10.y, $$10.z - (double)$$8, $$10.x + (double)$$8, $$10.y + 0.0625, $$10.z + (double)$$8, 1.0F, 1.0F, 0.0F
         );
         $$3.add($$11);
      }

      this.extractAdditionalHitboxes($$0, $$3, $$1);
      Vec3 $$12 = $$0.getViewVector($$1);
      return new HitboxesRenderState($$12.x, $$12.y, $$12.z, $$3.build());
   }

   protected void extractAdditionalHitboxes(T $$0, Builder<HitboxRenderState> $$1, float $$2) {
   }

   @Nullable
   private static Entity getServerSideEntity(Entity $$0) {
      IntegratedServer $$1 = Minecraft.getInstance().getSingleplayerServer();
      if ($$1 != null) {
         ServerLevel $$2 = $$1.getLevel($$0.level().dimension());
         if ($$2 != null) {
            return $$2.getEntity($$0.getId());
         }
      }

      return null;
   }
}
