package com.myriadbloom.world;

import com.myriadbloom.MyriadBloom;
import com.myriadbloom.api.MyriadBloomApi;
import com.myriadbloom.world.block.CandyBedBlock;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;

/**
 * 糖果世界的睡觉规则：只有糖果床能安全入睡，原版床会让人陷入永眠。
 */
@EventBusSubscriber(modid = MyriadBloom.MODID)
public final class CandySleepRules {
    private CandySleepRules() {
    }

    @SubscribeEvent
    public static void onCanSleep(CanPlayerSleepEvent event) {
        if (event.getProblem() != null) {
            return;
        }
        ServerPlayer player = event.getEntity();
        if (!MyriadBloomApi.isCandy(player.serverLevel())) {
            return;
        }
        if (event.getState().getBlock() instanceof CandyBedBlock) {
            return;
        }
        event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        player.hurt(CandyDamage.of(player.level(), CandyDamage.SWEET_DREAM, null), Float.MAX_VALUE);
        MyriadBloom.LOGGER.info("{} fell into an endless sweet dream", player.getGameProfile().getName());
    }
}
