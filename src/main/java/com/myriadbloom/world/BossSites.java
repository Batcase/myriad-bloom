package com.myriadbloom.world;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 记录霜境里各 BOSS 的据点坐标。
 *
 * <p>BOSS 存在时不断刷新坐标，被击败后清掉；罗盘据此判断该目标是否还值得指路。</p>
 */
public final class BossSites extends SavedData {
    private static final String NAME = "myriadbloom_boss_sites";
    /** bossId -> 坐标（BOSS 活着时的实时位置）。 */
    private final Map<String, BlockPos> sites = new HashMap<>();
    /** 已经被击败的 BOSS：罗盘不再指向它们。 */
    private final java.util.Set<String> defeated = new java.util.HashSet<>();

    public static BossSites of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(BossSites::new, BossSites::load), NAME);
    }

    private static BossSites load(CompoundTag tag, HolderLookup.Provider provider) {
        BossSites data = new BossSites();
        CompoundTag sites = tag.getCompound("sites");
        for (String key : sites.getAllKeys()) {
            long packed = sites.getLong(key);
            data.sites.put(key, BlockPos.of(packed));
        }
        CompoundTag beaten = tag.getCompound("defeated");
        for (String key : beaten.getAllKeys()) {
            if (beaten.getBoolean(key)) {
                data.defeated.add(key);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag sites = new CompoundTag();
        this.sites.forEach((key, pos) -> sites.putLong(key, pos.asLong()));
        tag.put("sites", sites);
        CompoundTag beaten = new CompoundTag();
        this.defeated.forEach(key -> beaten.putBoolean(key, true));
        tag.put("defeated", beaten);
        return tag;
    }

    public void record(String bossId, BlockPos pos) {
        if (!pos.equals(this.sites.get(bossId))) {
            this.sites.put(bossId, pos.immutable());
            this.setDirty();
        }
    }

    public void clear(String bossId) {
        boolean changed = this.sites.remove(bossId) != null;
        if (this.defeated.add(bossId)) {
            changed = true;
        }
        if (changed) {
            this.setDirty();
        }
    }

    public boolean isDefeated(String bossId) {
        return this.defeated.contains(bossId);
    }

    /** 重新放行（例如同一个据点又刷出 BOSS 时）。 */
    public void revive(String bossId) {
        if (this.defeated.remove(bossId)) {
            this.setDirty();
        }
    }

    public BlockPos get(String bossId) {
        return this.sites.get(bossId);
    }

    public Map<String, BlockPos> all() {
        return Map.copyOf(this.sites);
    }

    /** 便捷入口：记录某个 BOSS 的位置。 */
    public static void recordAt(ServerLevel level, ResourceLocation bossId, BlockPos pos) {
        of(level).record(bossId.getPath(), pos);
    }

    public static void clearAt(ServerLevel level, ResourceLocation bossId) {
        of(level).clear(bossId.getPath());
    }

    /**
     * 取某个 BOSS 当前应该指向的坐标。
     *
     * <p>优先用活体记录的实时位置；BOSS 还没被触发时用地图结构推算位置；已被击败则返回 null。</p>
     */
    public static BlockPos resolve(ServerLevel level, String bossId, BlockPos near) {
        BossSites data = of(level);
        if (data.isDefeated(bossId)) {
            return null;
        }
        BlockPos live = data.get(bossId);
        if (live != null) {
            return live;
        }
        return switch (bossId) {
            case "storm_prism" -> {
                // 迷宫按 512 格片区生成，中心就是片区正中
                int cx = Math.floorDiv(near.getX(), 512) * 512 + 256;
                int cz = Math.floorDiv(near.getZ(), 512) * 512 + 256;
                yield new BlockPos(cx, com.myriadbloom.world.gen.StormMaze.FLOOR_Y, cz);
            }
            case "glacial_conglomeration" -> {
                // 凝结之地的片区中心
                int[] centre = com.myriadbloom.world.gen.CongealedLandFeature.patchCentre(
                        near.getX() >> 4, near.getZ() >> 4);
                yield new BlockPos(centre[0], 64, centre[1]);
            }
            case "origin_ape" -> {
                // 雪堡里的 boss_spawner 标记，还没触发时也能找到
                BlockPos best = null;
                double bestDistance = Double.MAX_VALUE;
                for (com.myriadbloom.world.RegionLedger.Entry entry
                        : com.myriadbloom.world.RegionLedger.of(level).allEntries("boss_spawner")) {
                    double distance = entry.pos().distSqr(near);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = entry.pos();
                    }
                }
                yield best;
            }
            default -> null;
        };
    }
}
