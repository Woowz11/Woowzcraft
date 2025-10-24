package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class MyceliumBlock extends SpreadingSnowyDirtBlock {
    public static final MapCodec<MyceliumBlock> CODEC = simpleCodec(MyceliumBlock::new);

    @Override
    public MapCodec<MyceliumBlock> codec() {
        return CODEC;
    }

    public MyceliumBlock(BlockBehaviour.Properties p_54898_) {
        super(p_54898_);
    }

    @Override
    public void animateTick(BlockState BS, Level L, BlockPos BP, RandomSource RS) {
        super.animateTick(BS, L, BP, RS);
        if (RS.nextInt(10) == 0) {
            L.addParticle(
                ParticleTypes.MYCELIUM,
                (double) BP.getX() + RS.nextDouble(),
                (double) BP.getY() + 1.1,
                (double) BP.getZ() + RS.nextDouble(),
                0.0,
                0.0,
                0.0
            );
        }
    }
}