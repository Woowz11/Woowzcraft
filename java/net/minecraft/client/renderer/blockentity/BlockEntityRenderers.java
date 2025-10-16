package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityRenderers {
   private static final Map<BlockEntityType<?>, BlockEntityRendererProvider<?, ?>> PROVIDERS = Maps.<BlockEntityType<?>, BlockEntityRendererProvider<?, ?>>newHashMap(
      
   );

   private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
      BlockEntityType<? extends T> $$0, BlockEntityRendererProvider<T, S> $$1
   ) {
      PROVIDERS.put($$0, $$1);
   }

   public static Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> createEntityRenderers(BlockEntityRendererProvider.Context $$0) {
      Builder<BlockEntityType<?>, BlockEntityRenderer<?, ?>> $$1 = ImmutableMap.builder();
      PROVIDERS.forEach(($$2, $$3) -> {
         try {
            $$1.put($$2, $$3.create($$0));
         } catch (Exception var5) {
            throw new IllegalStateException("Failed to create model for " + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey($$2), var5);
         }
      });
      return $$1.build();
   }

   static {
      register(BlockEntityType.SIGN, SignRenderer::new);
      register(BlockEntityType.HANGING_SIGN, HangingSignRenderer::new);
      register(BlockEntityType.MOB_SPAWNER, SpawnerRenderer::new);
      register(BlockEntityType.PISTON, $$0 -> new PistonHeadRenderer());
      register(BlockEntityType.CHEST, ChestRenderer::new);
      register(BlockEntityType.ENDER_CHEST, ChestRenderer::new);
      register(BlockEntityType.TRAPPED_CHEST, ChestRenderer::new);
      register(BlockEntityType.ENCHANTING_TABLE, EnchantTableRenderer::new);
      register(BlockEntityType.LECTERN, LecternRenderer::new);
      register(BlockEntityType.END_PORTAL, $$0 -> new TheEndPortalRenderer());
      register(BlockEntityType.END_GATEWAY, $$0 -> new TheEndGatewayRenderer());
      register(BlockEntityType.BEACON, $$0 -> new BeaconRenderer());
      register(BlockEntityType.SKULL, SkullBlockRenderer::new);
      register(BlockEntityType.BANNER, BannerRenderer::new);
      register(BlockEntityType.STRUCTURE_BLOCK, $$0 -> new BlockEntityWithBoundingBoxRenderer());
      register(BlockEntityType.TEST_INSTANCE_BLOCK, TestInstanceRenderer::new);
      register(BlockEntityType.SHULKER_BOX, ShulkerBoxRenderer::new);
      register(BlockEntityType.BED, BedRenderer::new);
      register(BlockEntityType.CONDUIT, ConduitRenderer::new);
      register(BlockEntityType.BELL, BellRenderer::new);
      register(BlockEntityType.CAMPFIRE, CampfireRenderer::new);
      register(BlockEntityType.BRUSHABLE_BLOCK, BrushableBlockRenderer::new);
      register(BlockEntityType.DECORATED_POT, DecoratedPotRenderer::new);
      register(BlockEntityType.TRIAL_SPAWNER, TrialSpawnerRenderer::new);
      register(BlockEntityType.VAULT, VaultRenderer::new);
      register(BlockEntityType.COPPER_GOLEM_STATUE, CopperGolemStatueBlockRenderer::new);
      register(BlockEntityType.SHELF, ShelfRenderer::new);
   }
}
