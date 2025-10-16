package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import org.joml.Vector3f;

public class HeightMapRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int CHUNK_DIST = 2;
   private static final float BOX_HEIGHT = 0.09375F;

   public HeightMapRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      LevelAccessor $$7 = this.minecraft.level;
      VertexConsumer $$8 = $$1.getBuffer(RenderType.debugFilledBox());
      BlockPos $$9 = BlockPos.containing($$2, 0.0, $$4);

      for(int $$10 = -2; $$10 <= 2; ++$$10) {
         for(int $$11 = -2; $$11 <= 2; ++$$11) {
            ChunkAccess $$12 = $$7.getChunk($$9.offset($$10 * 16, 0, $$11 * 16));

            for(Entry<Heightmap.Types, Heightmap> $$13 : $$12.getHeightmaps()) {
               Heightmap.Types $$14 = (Heightmap.Types)$$13.getKey();
               ChunkPos $$15 = $$12.getPos();
               Vector3f $$16 = this.getColor($$14);

               for(int $$17 = 0; $$17 < 16; ++$$17) {
                  for(int $$18 = 0; $$18 < 16; ++$$18) {
                     int $$19 = SectionPos.sectionToBlockCoord($$15.x, $$17);
                     int $$20 = SectionPos.sectionToBlockCoord($$15.z, $$18);
                     float $$21 = (float)((double)((float)$$7.getHeight($$14, $$19, $$20) + (float)$$14.ordinal() * 0.09375F) - $$3);
                     ShapeRenderer.addChainedFilledBoxVertices(
                        $$0,
                        $$8,
                        (double)((float)$$19 + 0.25F) - $$2,
                        (double)$$21,
                        (double)((float)$$20 + 0.25F) - $$4,
                        (double)((float)$$19 + 0.75F) - $$2,
                        (double)($$21 + 0.09375F),
                        (double)((float)$$20 + 0.75F) - $$4,
                        $$16.x(),
                        $$16.y(),
                        $$16.z(),
                        1.0F
                     );
                  }
               }
            }
         }
      }
   }

   private Vector3f getColor(Heightmap.Types $$0) {
      return switch($$0) {
         case WORLD_SURFACE_WG -> new Vector3f(1.0F, 1.0F, 0.0F);
         case OCEAN_FLOOR_WG -> new Vector3f(1.0F, 0.0F, 1.0F);
         case WORLD_SURFACE -> new Vector3f(0.0F, 0.7F, 0.0F);
         case OCEAN_FLOOR -> new Vector3f(0.0F, 0.0F, 0.5F);
         case MOTION_BLOCKING -> new Vector3f(0.0F, 0.3F, 0.3F);
         case MOTION_BLOCKING_NO_LEAVES -> new Vector3f(0.0F, 0.5F, 0.5F);
         default -> throw new MatchException(null, null);
      };
   }
}
