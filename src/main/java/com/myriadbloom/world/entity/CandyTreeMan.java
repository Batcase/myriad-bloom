package com.myriadbloom.world.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 糖果树人：平时伪装成糖果树站着不动，玩家靠近后长出手脚并开始攻击。
 */
public class CandyTreeMan extends Monster {
    /** 伪装中（还像一棵树）。 */
    private static final EntityDataAccessor<Boolean> DATA_DISGUISED =
            SynchedEntityData.defineId(CandyTreeMan.class, EntityDataSerializers.BOOLEAN);
    /** 苏醒动画进度（0 = 树，40 = 完全长出手脚）。 */
    private static final EntityDataAccessor<Integer> DATA_WAKE =
            SynchedEntityData.defineId(CandyTreeMan.class, EntityDataSerializers.INT);
    /** 苏醒动画总时长。 */
    public static final int WAKE_TICKS = 40;
    /** 攻击动画（Blender Attack 动作）在游戏内持续的 tick 数。 */
    public static final int ATTACK_TICKS = 20;
    /** 攻击动画剩余 tick（同步到客户端驱动模型）。 */
    private static final EntityDataAccessor<Integer> DATA_ATTACK =
            SynchedEntityData.defineId(CandyTreeMan.class, EntityDataSerializers.INT);

    public CandyTreeMan(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.setNoAi(true);
    }

    public static AttributeSupplier.Builder treeManAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISGUISED, true);
        builder.define(DATA_WAKE, 0);
        builder.define(DATA_ATTACK, 0);
    }

    /** 只在实心地面、光照允许的地方自然生成。 */
    public static boolean checkTreeManSpawnRules(net.minecraft.world.entity.EntityType<CandyTreeMan> type,
                                                  net.minecraft.world.level.ServerLevelAccessor level,
                                                  net.minecraft.world.entity.MobSpawnType reason,
                                                  net.minecraft.core.BlockPos pos,
                                                  net.minecraft.util.RandomSource random) {
        var below = level.getBlockState(pos.below());
        return below.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                && !below.is(net.minecraft.tags.BlockTags.LEAVES)
                && net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean disguised() {
        return this.entityData.get(DATA_DISGUISED);
    }

    public int wakeProgress() {
        return this.entityData.get(DATA_WAKE);
    }

    public int attackTicks() {
        return this.entityData.get(DATA_ATTACK);
    }

    public int deathTicks() {
        return this.deathTime;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_ATTACK, ATTACK_TICKS);
        }
        return super.doHurtTarget(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.attackTicks() > 0) {
            this.entityData.set(DATA_ATTACK, this.attackTicks() - 1);
        }
        if (this.disguised()) {
            Player nearby = this.level().getNearestPlayer(this, 6.0D);
            if (nearby != null && !nearby.isCreative() && !nearby.isSpectator()) {
                this.entityData.set(DATA_DISGUISED, false);
                this.setNoAi(false);
                this.level().playSound(null, this.blockPosition(), SoundEvents.WOOD_BREAK,
                        SoundSource.HOSTILE, 1.4F, 0.7F);
                if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
                    server.sendParticles(ParticleTypes.CHERRY_LEAVES,
                            this.getX(), this.getY() + 1.0D, this.getZ(), 30, 0.8D, 0.6D, 0.8D, 0.02D);
                }
            }
            return;
        }
        if (this.wakeProgress() < WAKE_TICKS) {
            this.entityData.set(DATA_WAKE, this.wakeProgress() + 1);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Disguised", this.disguised());
        tag.putInt("Wake", this.wakeProgress());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_DISGUISED, tag.getBoolean("Disguised"));
        this.entityData.set(DATA_WAKE, tag.getInt("Wake"));
        if (!this.disguised()) {
            this.setNoAi(false);
        }
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        // 新模型约 5.04 格高（树冠顶到底部），宽约 1.96 格
        return EntityDimensions.scalable(1.9F, 5.1F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.disguised()) {
            this.entityData.set(DATA_DISGUISED, false);
            this.setNoAi(false);
        }
        return super.hurt(source, amount);
    }
}
