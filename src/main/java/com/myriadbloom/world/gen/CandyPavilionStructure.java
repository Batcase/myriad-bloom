package com.myriadbloom.world.gen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * 糖果水榭（candy pavilion）：只在糖果世界的糖水湖面上生成的 11x11 小亭子。
 *
 * <p>结构位置由结构集 {@code candy_pavilion} 每 16x16 区块投放一次（separation 4），
 * 因此任意 4x4 区块内最多只会有一个。真正的落点校验在 {@link CandyPavilionPiece#resolve}
 * 中完成：中心必须是糖水表面，且 11x11 范围内全部是糖水源头、上方为空，才会建造。
 * 中央糖果柱的高度随机取 2~8 格，使地板高于糖水面 2~8 格。</p>
 */
public class CandyPavilionStructure extends Structure {
    public static final MapCodec<CandyPavilionStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(settingsCodec(instance))
                    .apply(instance, CandyPavilionStructure::new));

    /** Vivid candy colours used by the generated pavilions. */
    private static final DyeColor[] COLORS = {
            DyeColor.PINK, DyeColor.LIGHT_BLUE, DyeColor.CYAN, DyeColor.YELLOW,
            DyeColor.ORANGE, DyeColor.LIME, DyeColor.GREEN, DyeColor.MAGENTA,
            DyeColor.PURPLE, DyeColor.RED, DyeColor.BLUE,
    };

    public CandyPavilionStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    @Override
    public StructureType<?> type() {
        return CandyStructures.CANDY_PAVILION.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        // Center the 11x11 footprint inside the chunk so one piece never straddles two chunks.
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int y = context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        RandomSource random = context.random();
        DyeColor color = COLORS[random.nextInt(COLORS.length)];
        int heightAboveWater = 2 + random.nextInt(7); // 2..8 blocks above the syrup surface
        BlockPos origin = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(origin,
                builder -> builder.addPiece(new CandyPavilionPiece(origin, color, heightAboveWater))));
    }
}
