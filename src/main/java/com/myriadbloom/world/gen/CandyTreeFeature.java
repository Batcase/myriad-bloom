package com.myriadbloom.world.gen;

import com.myriadbloom.CandyContent;
import com.myriadbloom.CandyBubblegum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 糖树：参考云杉的形态——细高树干、层层下垂的锥形树冠，荒野上稀疏分布。
 *
 * <p>每棵树的泡泡糖颜色随机，像一片彩色棉花糖林子。</p>
 */
public class CandyTreeFeature extends Feature<NoneFeatureConfiguration> {
    public CandyTreeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        if (!level.getBlockState(base.below()).isFaceSturdy(level, base.below(),
                net.minecraft.core.Direction.UP)) {
            return false;
        }
        if (!level.getBlockState(base).isAir()) {
            return false;
        }

        BlockState log = CandyContent.CANDY_LOG.get().defaultBlockState();
        var colours = new java.util.ArrayList<>(CandyBubblegum.BLOCKS.values());
        BlockState leaves = colours.get(random.nextInt(colours.size())).get().defaultBlockState();

        int height = 7 + random.nextInt(5);          // 7~11
        int top = height - 1;

        // 树干
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), log, 3);
        }

        // 云杉式树冠：从顶端往下，一圈圈半径 0/1/2 交替
        int y = top;
        int radius = 0;
        while (y > 2) {
            // 每层铺一个圆盘
            int r = radius;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > r + 1) {
                        continue;
                    }
                    if (dx == 0 && dz == 0 && y != top) {
                        continue;
                    }
                    BlockPos pos = base.above(y).offset(dx, 0, dz);
                    if (level.getBlockState(pos).isAir() || level.getBlockState(pos).is(log.getBlock())) {
                        if (Math.abs(dx) == r || Math.abs(dz) == r || r == 0) {
                            level.setBlock(pos, leaves, 3);
                        }
                    }
                }
            }
            // 层与层之间的“下垂”
            if (radius == 2) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos pos = base.above(y - 1).offset(dx, 0, dz);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, leaves, 3);
                        }
                    }
                }
            }
            y -= (radius == 2 ? 2 : 1);
            radius = radius == 0 ? 1 : (radius == 1 ? 2 : 1);
            if (y <= top - 2 && radius == 2) {
                radius = 1;
            }
        }

        // 顶部尖
        level.setBlock(base.above(top), leaves, 3);
        return true;
    }
}
