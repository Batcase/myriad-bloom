package com.myriadbloom.world.block;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * 泡泡糖树叶：走在上面会轻微弹跳，像在床垫上。
 */
public class BubblegumBlock extends Block {
    public BubblegumBlock(Properties properties) {
        super(properties);
    }

    /** 走路稍慢一点，软软的。 */
    @Override
    public float getSpeedFactor() {
        return 0.85F;
    }

    /** 落地时轻微弹起。 */
    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            return;
        }
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < -0.05D) {
            entity.setDeltaMovement(movement.x, -movement.y * 0.42D, movement.z);
            entity.resetFallDistance();
        }
    }

    /** 站上去的时候给一点点向上的力（像床）。 */
    @Override
    public void stepOn(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                       net.minecraft.world.level.block.state.BlockState state, Entity entity) {
        if (!entity.isSuppressingBounce() && entity.onGround()) {
            Vec3 movement = entity.getDeltaMovement();
            if (Math.abs(movement.y) < 0.02D) {
                entity.setDeltaMovement(movement.x, 0.16D, movement.z);
            }
        }
        super.stepOn(level, pos, state, entity);
    }
}
