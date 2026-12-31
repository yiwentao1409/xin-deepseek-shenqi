package com.example.sovereignslayer.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = Entity.class, priority = 0)
public abstract class EntityForceRemoveMixin {

    @Shadow
    private Entity.RemovalReason removalReason;

    @Shadow
    protected EntityInLevelCallback levelCallback;

    @Shadow
    public abstract List<Entity> getPassengers();

    @Shadow
    public abstract void stopRiding();

    @Shadow
    public abstract void onRemovedFromWorld();

    @Inject(method = "setRemoved", at = @At("HEAD"), cancellable = true)
    private void forceRemove(Entity.RemovalReason reason, CallbackInfo ci) {
        if (this.removalReason == null) {
            this.removalReason = reason;
        }

        if (this.removalReason.shouldDestroy()) {
            this.stopRiding();
        }

        for (Entity passenger : this.getPassengers()) {
            passenger.stopRiding();
        }

        if (this.levelCallback != null) {
            this.levelCallback.onRemove(reason);
        }

        this.onRemovedFromWorld();

        ci.cancel();
    }
}
