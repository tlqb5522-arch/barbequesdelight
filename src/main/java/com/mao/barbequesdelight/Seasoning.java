package com.mao.barbequesdelight;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

import java.util.List;
import java.util.Locale;

/** What can be sprinkled on a skewer, and what each does to it. */
public enum Seasoning implements StringRepresentable {
    CUMIN(ChatFormatting.YELLOW, 0xFFFF55, true),
    PEPPER(ChatFormatting.GRAY, 0xAAAAAA, true),
    CHILI(ChatFormatting.RED, 0xFF5555, true),
    HONEY_MUSTARD(ChatFormatting.YELLOW, 0xFFD23C, false),
    BUFFALO(ChatFormatting.GOLD, 0xFF7A1E, false),
    BARBEQUE(ChatFormatting.GOLD, 0xA0441A, false);

    public static final Codec<Seasoning> CODEC = StringRepresentable.fromEnum(Seasoning::values);
    public static final StreamCodec<ByteBuf, Seasoning> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> values()[Math.floorMod(i, values().length)], Seasoning::ordinal);

    private static final float FAST = 0.8F;

    public final ChatFormatting format;
    public final int color;
    /** Powders last longer than sauces. */
    public final boolean powder;

    Seasoning(ChatFormatting format, int color, boolean powder) {
        this.format = format;
        this.color = color;
        this.powder = powder;
    }

    public String itemName() {
        return getSerializedName() + (powder ? "_powder" : "_sauce");
    }

    public MutableComponent title() {
        return Component.translatable("barbequesdelight.seasoning." + getSerializedName()).withStyle(format);
    }

    public MutableComponent info() {
        return Component.translatable("barbequesdelight.tooltip." + getSerializedName()).withStyle(ChatFormatting.GRAY);
    }

    /** Marks a skewer as seasoned and changes how it eats. */
    public void season(ItemStack skewer) {
        skewer.set(BBQItems.SEASONING, this);
        FoodProperties food = skewer.get(DataComponents.FOOD);
        Consumable eating = skewer.get(DataComponents.CONSUMABLE);
        if (food == null || eating == null) return;
        if (this == CHILI) {
            skewer.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), food.saturation(), true));
        }
        skewer.set(DataComponents.CONSUMABLE, new Consumable(
                this == PEPPER ? FAST : eating.consumeSeconds(), eating.animation(), eating.sound(),
                eating.hasConsumeParticles(), eating.onConsumeEffects().stream().map(this::flavor).toList()));
    }

    private ConsumeEffect flavor(ConsumeEffect effect) {
        if (!(effect instanceof ApplyStatusEffectsConsumeEffect status)) return effect;
        List<MobEffectInstance> changed = status.effects().stream().map(e -> switch (this) {
            case HONEY_MUSTARD -> new MobEffectInstance(e.getEffect(), e.getDuration() / 2, e.getAmplifier());
            case BUFFALO -> new MobEffectInstance(e.getEffect(), e.getDuration() / 2, e.getAmplifier() + 1);
            case BARBEQUE -> new MobEffectInstance(e.getEffect(), e.getDuration() * 2, e.getAmplifier());
            default -> e;
        }).toList();
        float chance = this == HONEY_MUSTARD ? Math.min(1.0F, status.probability() * 2) : status.probability();
        return new ApplyStatusEffectsConsumeEffect(changed, chance);
    }

    public void onEaten(ServerLevel level, LivingEntity eater) {
        switch (this) {
            case CHILI, BUFFALO -> eater.hurtServer(level, eater.damageSources().inFire(), 2.0F);
            case CUMIN -> eater.heal(2.0F);
            default -> {
            }
        }
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
