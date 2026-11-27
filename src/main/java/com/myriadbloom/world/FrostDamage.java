package com.myriadbloom.world;

import com.myriadbloom.api.MyriadBloomApi;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** 霜境的死亡提示：每种死因对应一条自定义文本。 */
public final class FrostDamage {
    public static final ResourceKey<DamageType> FROSTBITE = key("frostbite");
    public static final ResourceKey<DamageType> STORM_LOST = key("storm_lost");
    public static final ResourceKey<DamageType> ORIGIN_APE = key("origin_ape");
    public static final ResourceKey<DamageType> GLACIAL = key("glacial_conglomeration");
    public static final ResourceKey<DamageType> STORM_PRISM = key("storm_prism");
    public static final ResourceKey<DamageType> ICE_SHARD = key("ice_shard");
    public static final ResourceKey<DamageType> TIME_KEEPER = key("time_keeper");

    private FrostDamage() {
    }

    private static ResourceKey<DamageType> key(String path) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, MyriadBloomApi.id(path));
    }

    /** 造一个伤害源；attacker 可以为 null。 */
    public static DamageSource of(Level level, ResourceKey<DamageType> type, Entity attacker) {
        var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type);
        return new DamageSource(holder, attacker, attacker);
    }
}
