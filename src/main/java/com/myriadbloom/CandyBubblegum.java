package com.myriadbloom;

import com.myriadbloom.world.block.BubblegumBlock;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** 十六种颜色的泡泡糖树叶：像棉花糖一样有各种颜色。 */
public final class CandyBubblegum {
    public static final Map<DyeColor, DeferredBlock<BubblegumBlock>> BLOCKS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredItem<BlockItem>> ITEMS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName() + "_bubblegum";
            DeferredBlock<BubblegumBlock> block = MyriadBloom.BLOCKS.register(name,
                    () -> new BubblegumBlock(BlockBehaviour.Properties.of()
                            .mapColor(color.getMapColor())
                            .strength(0.4F)
                            .sound(SoundType.WOOL)
                            .noOcclusion()));
            BLOCKS.put(color, block);
            ITEMS.put(color, MyriadBloom.ITEMS.registerSimpleBlockItem(name, block));
        }
    }

    private CandyBubblegum() {
    }

    public static List<DeferredItem<BlockItem>> tabItems() {
        return new ArrayList<>(ITEMS.values());
    }

    public static DeferredBlock<BubblegumBlock> get(DyeColor color) {
        return BLOCKS.get(color);
    }
}
