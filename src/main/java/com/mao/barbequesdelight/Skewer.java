package com.mao.barbequesdelight;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** The skewers, each with a raw and a grilled item. */
public enum Skewer {
    COD(7, 1.0F),
    SALMON(7, 1.0F),
    CHICKEN(7, 0.7F),
    MUSHROOM(6, 0.4F),
    BEEF(8, 0.7F, MobEffects.STRENGTH, 1800, 0.5F),
    LAMB(12, 0.8F, MobEffects.REGENERATION, 1800, 0.5F),
    RABBIT(10, 0.8F, MobEffects.JUMP_BOOST, 1800, 1.0F),
    PORK_SAUSAGE(8, 0.7F, MobEffects.RESISTANCE, 1800, 0.5F),
    POTATO(6, 0.6F, ModEffects.NOURISHMENT, 1800, 0.5F),
    VEGETABLE(5, 0.5F, MobEffects.REGENERATION, 1200, 0.25F);

    public final int nutrition;
    public final float saturation;
    public final @Nullable Holder<MobEffect> effect;
    public final int duration;
    public final float chance;

    Skewer(int nutrition, float saturation) {
        this(nutrition, saturation, null, 0, 0);
    }

    Skewer(int nutrition, float saturation, @Nullable Holder<MobEffect> effect, int duration, float chance) {
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.effect = effect;
        this.duration = duration;
        this.chance = chance;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
