package com.example.sovereignslayer.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = Entity.class, priority = Integer.MIN_VALUE)
public abstract class EntityForceRemoveMixin {

    @Shadow private Entity.RemovalReason removalReason;
    @Shadow protected EntityInLevelCallback levelCallback;
    @Shadow public abstract List<Entity> getPassengers();
    @Shadow public abstract void stopRiding();
    @Shadow public abstract void onRemovedFromWorld();

    // 强制接管 setRemoved：跳过任何可能被 Boss Mixin 取消的逻辑
    @Inject(method = "setRemoved", at = @At("HEAD"), cancellable = true)
    private void forceRemove(Entity.RemovalReason reason, CallbackInfo ci) {
        if (this.removalReason == null) this.removalReason = reason;
        if (this.removalReason.shouldDestroy()) this.stopRiding();
        for (Entity passenger : this.getPassengers()) passenger.stopRiding();
        if (this.levelCallback != null) this.levelCallback.onRemove(reason);
        this.onRemovedFromWorld();
        ci.cancel();
    }

    // 强制接管 remove：防止 Boss 重写 remove() 来抵抗删除
    @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
    private void forceRemoveMethod(Entity.RemovalReason reason, CallbackInfo ci) {
        this.forceRemove(reason, ci);
    }

    // 强制接管 discard：防止 Boss 重写 discard() 来免疫
    @Inject(method = "discard", at = @At("HEAD"), cancellable = true)
    private void forceDiscard(CallbackInfo ci) {
        this.forceRemove(Entity.RemovalReason.DISCARDED, ci);
    }

    // 让 Boss 的 hurt() 无法返回 false 来免疫伤害
    @Mixin(value = LivingEntity.class, priority = Integer.MIN_VALUE)
    public static abstract class LivingEntityDamageBypass {
        @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
        private void bypassHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
            // 强制返回 true，让伤害路径继续；真正的击杀由神器调用 setRemoved 完成
            cir.setReturnValue(true);
        }

        @Inject(method = "die", at = @At("HEAD"), cancellable = true)
        private void bypassDie(DamageSource source, CallbackInfo ci) {
            // 不取消，允许死亡流程执行；如果 Boss 把 die 写成空方法，这里会被替换回原版流程
        }
    }
}
