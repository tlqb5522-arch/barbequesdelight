package com.mao.barbequesdelight.item;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The skewers that went into a wrap, sandwich or bowl. */
public record SkewerContents(List<ItemStack> skewers) {
    public static final Codec<SkewerContents> CODEC = ItemStack.CODEC.listOf().xmap(SkewerContents::new, SkewerContents::skewers);
    public static final StreamCodec<RegistryFriendlyByteBuf, SkewerContents> STREAM_CODEC =
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()).map(SkewerContents::new, SkewerContents::skewers);

    // ItemStack has no equals of its own; without these two equal wraps would never stack.
    @Override
    public boolean equals(Object other) {
        return other instanceof SkewerContents contents && ItemStack.listMatches(skewers, contents.skewers);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashStackList(skewers);
    }
}
