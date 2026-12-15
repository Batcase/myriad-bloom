package com.myriadbloom.mixin;

import com.myriadbloom.api.MyriadBloomApi;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 糖果世界天气写死为晴天。
 *
 * <p>原版天气是全维度共享的：主世界下雨/雷暴时，其他维度也会一起变天。这里在 {@link Level}
 * 的降雨、雷暴和局部降雨入口上按维度拦截，糖果世界永远返回 0 / false，不影响主世界和霜境。
 * 配合 {@code BlizzardMechanic} 的维度判断，糖果世界不会再出现雪花或雨。</p>
 */
@Mixin(Level.class)
public abstract class CandyWeatherMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void myriadbloom$candyClearRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (MyriadBloomApi.isCandy((Level) (Object) this)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void myriadbloom$candyClearThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (MyriadBloomApi.isCandy((Level) (Object) this)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "isRainingAt", at = @At("HEAD"), cancellable = true)
    private void myriadbloom$candyNoRainAt(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (MyriadBloomApi.isCandy((Level) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
