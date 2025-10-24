package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ParticleLeavesBlock extends LeavesBlock {
    public static final MapCodec<ParticleLeavesBlock> CODEC = RecordCodecBuilder.mapCodec(
        p_375713_ -> p_375713_.group(
                    ExtraCodecs.POSITIVE_INT.fieldOf("chance").forGetter(p_375878_ -> p_375878_.chance),
                    ParticleTypes.CODEC.fieldOf("particle").forGetter(p_376627_ -> p_376627_.particle),
                    propertiesCodec()
                )
                .apply(p_375713_, ParticleLeavesBlock::new)
    );
    private final ParticleOptions particle;
    private final int chance;

    @Override
    public MapCodec<ParticleLeavesBlock> codec() {
        return CODEC;
    }

    public ParticleLeavesBlock(int p_377019_, ParticleOptions p_378342_, BlockBehaviour.Properties p_377172_) {
        super(p_377172_);
        this.chance = p_377019_;
        this.particle = p_378342_;
    }

    @Override
    public void animateTick(BlockState BS, Level L, BlockPos BP, RandomSource RS) {
        super.animateTick(BS, L, BP, RS);
        if (RS.nextInt(this.chance) == 0) {
            BlockPos blockpos = BP.below();
            BlockState blockstate = L.getBlockState(blockpos);
            if (!isFaceFull(blockstate.getCollisionShape(L, blockpos), Direction.UP)) {
                ParticleUtils.spawnParticleBelow(L, BP, RS, this.particle);
            }
        }
    }
}