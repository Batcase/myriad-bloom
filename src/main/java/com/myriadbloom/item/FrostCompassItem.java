package com.myriadbloom.item;

import com.myriadbloom.api.MyriadBloomApi;
import com.myriadbloom.world.BossSites;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 霜境罗盘：右键切换要追踪的 BOSS，HUD 会给出方向。
 *
 * <p>坐标来自 {@link BossSites}：BOSS 被击败后记录会被清除，罗盘便自动转向其它仍在的目标。</p>
 */
public class FrostCompassItem extends Item {
    /** 可追踪的 BOSS：id + 语言键。 */
    public static final List<String> TARGETS = List.of(
            "origin_ape", "glacial_conglomeration", "storm_prism", "time_keeper");

    private static final String TAG_TARGET = "myriadbloom_compass_target";

    public FrostCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 霜境罗盘只在霜境维度有效；其他维度会被伟力干扰，无法切换目标。
        if (!MyriadBloomApi.isMyriadBloom(level)) {
            if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(Component.translatable(
                        "item.myriadbloom.frost_compass.unusable"), true);
                level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.PLAYERS, 0.5F, 1.2F);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        String current = target(stack);
        int index = TARGETS.indexOf(current);
        String next = TARGETS.get((index + 1) % TARGETS.size());
        setTarget(stack, next);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "item.myriadbloom.frost_compass.selected",
                    Component.translatable("boss.myriadbloom." + next)), true);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH,
                SoundSource.PLAYERS, 0.6F, 1.4F);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot,
                              boolean selected) {
        if (level.isClientSide || !(level instanceof ServerLevel server) || entity.tickCount % 20 != 0) {
            return;
        }
        // 离开霜境后不再更新/保留据点坐标，HUD 只显示被干扰的乱码。
        if (!MyriadBloomApi.isMyriadBloom(server)) {
            var data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                CompoundTag tag = data.copyTag();
                if (tag.contains("myriadbloom_compass_pos")) {
                    tag.remove("myriadbloom_compass_pos");
                    stack.set(DataComponents.CUSTOM_DATA,
                            net.minecraft.world.item.component.CustomData.of(tag));
                }
            }
            return;
        }
        // 选中的 BOSS 已被清除时，自动落到下一个仍有据点的目标上
        var anchor = entity.blockPosition();
        String picked = target(stack);
        BlockPos site = BossSites.resolve(server, picked, anchor);
        if (site == null) {
            for (String candidate : TARGETS) {
                BlockPos candidateSite = BossSites.resolve(server, candidate, anchor);
                if (candidateSite != null) {
                    picked = candidate;
                    site = candidateSite;
                    setTarget(stack, picked);
                    break;
                }
            }
        }
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (site == null) {
            tag.remove("myriadbloom_compass_pos");
        } else {
            tag.putLong("myriadbloom_compass_pos", site.asLong());
        }
        stack.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
    }

    public static String target(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return tag.contains(TAG_TARGET) ? tag.getString(TAG_TARGET) : TARGETS.get(0);
    }

    public static void setTarget(ItemStack stack, String target) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        tag.putString(TAG_TARGET, target);
        stack.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
    }

    /** 罗盘该指向的坐标；没有有效据点时返回 null。 */
    public static BlockPos resolveTarget(ItemStack stack, ServerLevel level) {
        return BossSites.of(level).get(target(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("item.myriadbloom.frost_compass.current",
                Component.translatable("boss.myriadbloom." + target(stack)))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.myriadbloom.frost_compass.desc")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
