package com.mao.barbequesdelight.item;

import com.mao.barbequesdelight.BBQItems;
import com.mao.barbequesdelight.Seasoning;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SkewerItem extends Item {
    public SkewerItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Seasoning seasoning = stack.get(BBQItems.SEASONING);
        if (seasoning == null) return super.getName(stack);
        return Component.translatable("barbequesdelight.seasoned", super.getName(stack), seasoning.title()).withStyle(seasoning.format);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        Seasoning seasoning = stack.get(BBQItems.SEASONING);
        ItemStack rest = super.finishUsingItem(stack, level, entity);
        if (seasoning != null && level instanceof ServerLevel server) seasoning.onEaten(server, entity);
        return rest;
    }
}
