package com.example.sovereignslayer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SovereignSlayerItem extends Item {

    public SovereignSlayerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide && entity instanceof LivingEntity) {
            // 直接标记实体为 DISCARDED，跳过所有伤害计算、限伤、无敌帧和死亡动画
            entity.setRemoved(Entity.RemovalReason.DISCARDED);
        }
        // 返回 true 阻止后续常规伤害逻辑
        return true;
    }
}
