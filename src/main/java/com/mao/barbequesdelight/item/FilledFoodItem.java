package com.mao.barbequesdelight.item;

import com.mao.barbequesdelight.BBQItems;
import com.mao.barbequesdelight.Seasoning;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Food made with skewers, which passes on what those skewers do. */
public class FilledFoodItem extends Item {
    public FilledFoodItem(Properties properties) {
        super(properties);
    }

    public static void fill(ItemStack food, List<ItemStack> skewers) {
        food.set(BBQItems.CONTENTS, new SkewerContents(List.copyOf(skewers)));
        FoodProperties own = food.get(DataComponents.FOOD);
        Consumable eating = food.get(DataComponents.CONSUMABLE);
        if (own == null || eating == null) return;
        boolean always = own.canAlwaysEat();
        float seconds = eating.consumeSeconds();
        List<ConsumeEffect> effects = new ArrayList<>(eating.onConsumeEffects());
        Set<Holder<MobEffect>> known = new HashSet<>();
        effects.forEach(effect -> addKnown(effect, known));
        for (ItemStack skewer : skewers) {
            FoodProperties other = skewer.get(DataComponents.FOOD);
            Consumable otherEating = skewer.get(DataComponents.CONSUMABLE);
            if (other != null) always |= other.canAlwaysEat();
            if (otherEating == null) continue;
            seconds = Math.min(seconds, otherEating.consumeSeconds());
            for (ConsumeEffect effect : otherEating.onConsumeEffects()) {
                if (addKnown(effect, known)) effects.add(effect);
            }
        }
        food.set(DataComponents.FOOD, new FoodProperties(own.nutrition(), own.saturation(), always));
        food.set(DataComponents.CONSUMABLE, new Consumable(seconds, eating.animation(), eating.sound(), eating.hasConsumeParticles(), effects));
    }

    /** True if the effect brings anything that is not there yet. */
    private static boolean addKnown(ConsumeEffect effect, Set<Holder<MobEffect>> known) {
        if (!(effect instanceof ApplyStatusEffectsConsumeEffect status)) return true;
        boolean fresh = false;
        for (var instance : status.effects()) fresh |= known.add(instance.getEffect());
        return fresh;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        SkewerContents contents = stack.get(BBQItems.CONTENTS);
        ItemStack rest = super.finishUsingItem(stack, level, entity);
        if (contents != null && level instanceof ServerLevel server) {
            for (ItemStack skewer : contents.skewers()) {
                Seasoning seasoning = skewer.get(BBQItems.SEASONING);
                if (seasoning != null) seasoning.onEaten(server, entity);
            }
        }
        return rest;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        SkewerContents contents = stack.get(BBQItems.CONTENTS);
        if (contents != null) contents.skewers().forEach(s -> lines.accept(s.getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        super.appendHoverText(stack, context, display, lines, flag);
    }
}
