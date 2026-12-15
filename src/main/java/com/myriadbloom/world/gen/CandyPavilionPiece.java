package com.myriadbloom.world.gen;

import com.myriadbloom.CandyBlocks;
import com.myriadbloom.CandyContent;
import com.myriadbloom.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * The single piece of the candy pavilion.
 *
 * <p>Layout (all relative to the centre column, 11x11 footprint):</p>
 * <ul>
 *   <li>floor: outer border + central cross of the structure's candy block, four 4x4 stained-glass
 *       quadrants matching that candy colour;</li>
 *   <li>walls: one block high, a ring of the same candy block;</li>
 *   <li>corner lamps: {@code myriadbloom:candy_lamp} on top of the four wall corners;</li>
 *   <li>centre: an empty vanilla spawner one block above the floor;</li>
 *   <li>support: a single central pillar of the candy block from the syrup surface up to the
 *       floor; the floor is 2..8 blocks above the syrup surface.</li>
 * </ul>
 */
public class CandyPavilionPiece extends StructurePiece {
    private static final int RADIUS = 5;
    private static final int HEIGHT_BELOW = 24;
    private static final int HEIGHT_ABOVE = 16;
    private static final String ORIGIN_TAG = "Origin";

    private final BlockPos origin;
    private final DyeColor color;
    private final int heightAboveWater;

    private boolean resolved;
    private boolean valid;
    private int waterY;
    private int floorY;

    public CandyPavilionPiece(BlockPos origin, DyeColor color, int heightAboveWater) {
        super(CandyStructures.CANDY_PAVILION_PIECE.get(), 0, new BoundingBox(
                origin.getX() - RADIUS, origin.getY() - HEIGHT_BELOW, origin.getZ() - RADIUS,
                origin.getX() + RADIUS, origin.getY() + HEIGHT_ABOVE, origin.getZ() + RADIUS));
        this.origin = origin;
        this.color = color;
        this.heightAboveWater = Math.max(2, Math.min(8, heightAboveWater));
    }

    private CandyPavilionPiece(BlockPos origin, DyeColor color, int heightAboveWater,
                               boolean resolved, boolean valid, int waterY, int floorY) {
        this(origin, color, heightAboveWater);
        this.resolved = resolved;
        this.valid = valid;
        this.waterY = waterY;
        this.floorY = floorY;
    }

    public static CandyPavilionPiece fromTag(CompoundTag tag) {
        BlockPos origin = BlockPos.of(tag.getLong(ORIGIN_TAG));
        DyeColor[] values = DyeColor.values();
        int colorIndex = tag.getInt("Color");
        if (colorIndex < 0 || colorIndex >= values.length) {
            colorIndex = DyeColor.PINK.ordinal();
        }
        return new CandyPavilionPiece(origin, values[colorIndex], tag.getInt("Height"),
                tag.getBoolean("Resolved"), tag.getBoolean("Valid"),
                tag.getInt("WaterY"), tag.getInt("FloorY"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putLong(ORIGIN_TAG, this.origin.asLong());
        tag.putInt("Color", this.color.ordinal());
        tag.putInt("Height", this.heightAboveWater);
        tag.putBoolean("Resolved", this.resolved);
        tag.putBoolean("Valid", this.valid);
        tag.putInt("WaterY", this.waterY);
        tag.putInt("FloorY", this.floorY);
    }

    /**
     * Finds the topmost non-air block at the centre and verifies this is an open syrup lake at least
     * 11x11 large. The pillar is then one block wide under the centre.
     */
    private boolean resolve(WorldGenLevel level) {
        if (this.resolved) {
            return this.valid;
        }
        this.resolved = true;
        int cx = this.origin.getX();
        int cz = this.origin.getZ();
        int water = -1;
        for (int y = level.getMaxBuildHeight() - 1; y >= level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(cx, y, cz);
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            if (state.is(ModBlocks.SYRUP.get()) && state.getFluidState().isSource()) {
                water = y;
            }
            break;
        }
        if (water < 0) {
            return false;
        }
        // >10x10 syrup surface: the 11x11 footprint itself must be a full source lake.
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                BlockPos pos = new BlockPos(cx + dx, water, cz + dz);
                BlockState state = level.getBlockState(pos);
                if (!state.is(ModBlocks.SYRUP.get()) || !state.getFluidState().isSource()) {
                    return false;
                }
            }
        }
        int floor = water + 1 + this.heightAboveWater;
        // The structure must have clean air above the lake so it never cuts through terrain or trees.
        for (int y = water + 1; y <= floor + 2; y++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (!level.getBlockState(new BlockPos(cx + dx, y, cz + dz)).isAir()) {
                        return false;
                    }
                }
            }
        }
        this.waterY = water;
        this.floorY = floor;
        this.valid = true;
        return true;
    }

    private static BlockState stainedGlass(DyeColor color) {
        Block block = switch (color) {
            case WHITE -> Blocks.WHITE_STAINED_GLASS;
            case ORANGE -> Blocks.ORANGE_STAINED_GLASS;
            case MAGENTA -> Blocks.MAGENTA_STAINED_GLASS;
            case LIGHT_BLUE -> Blocks.LIGHT_BLUE_STAINED_GLASS;
            case YELLOW -> Blocks.YELLOW_STAINED_GLASS;
            case LIME -> Blocks.LIME_STAINED_GLASS;
            case PINK -> Blocks.PINK_STAINED_GLASS;
            case GRAY -> Blocks.GRAY_STAINED_GLASS;
            case LIGHT_GRAY -> Blocks.LIGHT_GRAY_STAINED_GLASS;
            case CYAN -> Blocks.CYAN_STAINED_GLASS;
            case PURPLE -> Blocks.PURPLE_STAINED_GLASS;
            case BLUE -> Blocks.BLUE_STAINED_GLASS;
            case BROWN -> Blocks.BROWN_STAINED_GLASS;
            case GREEN -> Blocks.GREEN_STAINED_GLASS;
            case RED -> Blocks.RED_STAINED_GLASS;
            case BLACK -> Blocks.BLACK_STAINED_GLASS;
        };
        return block.defaultBlockState();
    }

    private static void place(WorldGenLevel level, BoundingBox box, BlockPos pos, BlockState state) {
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        if (!this.resolve(level)) {
            return;
        }
        BlockState candy = CandyBlocks.CANDY.get(this.color).get().defaultBlockState();
        BlockState glass = stainedGlass(this.color);
        BlockState lamp = CandyContent.CANDY_LAMP.get().defaultBlockState();
        int cx = this.origin.getX();
        int cz = this.origin.getZ();

        // Centre support column, from the water surface up to the underside of the floor.
        for (int y = this.waterY + 1; y < this.floorY; y++) {
            place(level, box, new BlockPos(cx, y, cz), candy);
        }

        // Floor, wall ring, corner lamps.
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                boolean border = dx == -RADIUS || dx == RADIUS || dz == -RADIUS || dz == RADIUS;
                boolean cross = dx == 0 || dz == 0;
                place(level, box, new BlockPos(cx + dx, this.floorY, cz + dz),
                        border || cross ? candy : glass);
                if (border) {
                    place(level, box, new BlockPos(cx + dx, this.floorY + 1, cz + dz), candy);
                }
                if (border && Math.abs(dx) == RADIUS && Math.abs(dz) == RADIUS) {
                    place(level, box, new BlockPos(cx + dx, this.floorY + 2, cz + dz), lamp);
                }
            }
        }
        // Empty spawner at the centre, one block above the floor (vanilla spawner without data).
        place(level, box, new BlockPos(cx, this.floorY + 1, cz), Blocks.SPAWNER.defaultBlockState());
    }
}
