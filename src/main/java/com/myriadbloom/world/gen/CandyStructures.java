package com.myriadbloom.world.gen;

import com.myriadbloom.MyriadBloom;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Structure types and pieces of the candy dimension. */
public final class CandyStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, MyriadBloom.MODID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, MyriadBloom.MODID);

    /** 糖果水榭：糖水湖面上的 11x11 糖果亭子，中央一根糖果柱支撑。 */
    public static final DeferredHolder<StructureType<?>, StructureType<CandyPavilionStructure>> CANDY_PAVILION =
            STRUCTURE_TYPES.register("candy_pavilion", () -> () -> CandyPavilionStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> CANDY_PAVILION_PIECE =
            STRUCTURE_PIECES.register("candy_pavilion", () -> (context, tag) -> CandyPavilionPiece.fromTag(tag));

    public static void register(net.neoforged.bus.api.IEventBus bus) {
        STRUCTURE_TYPES.register(bus);
        STRUCTURE_PIECES.register(bus);
    }

    private CandyStructures() {
    }
}
