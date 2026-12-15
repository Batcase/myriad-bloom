package com.myriadbloom.world;

import com.myriadbloom.api.MyriadBloomApi;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** 糖果世界的死亡提示。 */
public final class CandyDamage {
    public static final ResourceKey<DamageType> SWEET_DREAM =
            ResourceKey.create(Registries.DAMAGE_TYPE, MyriadBloomApi.id("sweet_dream"));

    private CandyDamage() {
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> type, Entity attacker) {
        var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type);
        return new DamageSource(holder, attacker, attacker);
    }
}
