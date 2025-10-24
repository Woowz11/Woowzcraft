package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class CryingObsidianBlock extends Block {
    public static final MapCodec<CryingObsidianBlock> CODEC = simpleCodec(CryingObsidianBlock::new);

    @Override
    public MapCodec<CryingObsidianBlock> codec() {
        return CODEC;
    }

    public CryingObsidianBlock(BlockBehaviour.Properties p_52371_) {
        super(p_52371_);
    }

    @Override
    public void animateTick(BlockState BS, Level L, BlockPos BP, RandomSource RS) {
        if (RS.nextInt(5) == 0) {
            Direction direction = Direction.getRandom(RS);
            if (direction != Direction.UP) {
                BlockPos blockpos = BP.relative(direction);
                BlockState blockstate = L.getBlockState(blockpos);
                if (!BS.canOcclude() || !blockstate.isFaceSturdy(L, blockpos, direction.getOpposite())) {
                    double d0 = direction.getStepX() == 0 ? RS.nextDouble() : 0.5 + (double)direction.getStepX() * 0.6;
                    double d1 = direction.getStepY() == 0 ? RS.nextDouble() : 0.5 + (double)direction.getStepY() * 0.6;
                    double d2 = direction.getStepZ() == 0 ? RS.nextDouble() : 0.5 + (double)direction.getStepZ() * 0.6;
                    L.addParticle(
                        ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
                        (double) BP.getX() + d0,
                        (double) BP.getY() + d1,
                        (double) BP.getZ() + d2,
                        0.0,
                        0.0,
                        0.0
                    );
                }
            }
        }
    }
}