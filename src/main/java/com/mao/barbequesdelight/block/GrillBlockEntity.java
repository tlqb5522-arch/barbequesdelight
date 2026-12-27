package com.mao.barbequesdelight.block;

import com.mao.barbequesdelight.BBQBlocks;
import com.mao.barbequesdelight.BBQItems;
import com.mao.barbequesdelight.BBQRecipes;
import com.mao.barbequesdelight.Seasoning;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import vectorwing.farmersdelight.common.block.entity.HeatableBlockEntity;
import vectorwing.farmersdelight.common.registry.ModParticleTypes;
import vectorwing.farmersdelight.common.registry.ModSounds;

import java.util.List;

/**
 * Each skewer cooks for half its time, waits to be flipped, cooks the other half, and
 * burns when left on for as long again.
 */
public class GrillBlockEntity extends BlockEntity implements HeatableBlockEntity, Slots {
    private static final AABB AREA = new AABB(1 / 16.0, 13 / 16.0, 1 / 16.0, 15 / 16.0, 1, 15 / 16.0);

    private static final class Place {
        static final Codec<Place> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.OPTIONAL_CODEC.fieldOf("item").forGetter(p -> p.item),
                Codec.INT.fieldOf("time").forGetter(p -> p.time),
                Codec.INT.fieldOf("duration").forGetter(p -> p.duration),
                Codec.BOOL.fieldOf("flipped").forGetter(p -> p.flipped),
                Codec.BOOL.fieldOf("burnt").forGetter(p -> p.burnt)
        ).apply(i, Place::new));

        ItemStack item;
        int time;
        int duration;
        boolean flipped;
        boolean burnt;

        Place(ItemStack item, int time, int duration, boolean flipped, boolean burnt) {
            this.item = item;
            this.time = time;
            this.duration = duration;
            this.flipped = flipped;
            this.burnt = burnt;
        }

        static Place empty() {
            return new Place(ItemStack.EMPTY, 0, 0, false, false);
        }

        boolean canFlip() {
            return !item.isEmpty() && !flipped && !burnt && time >= duration / 2;
        }

        boolean done() {
            return flipped && time >= duration;
        }

        boolean smoking() {
            return burnt || canFlip() || done();
        }
    }

    private final Place[] places = {Place.empty(), Place.empty()};

    public GrillBlockEntity(BlockPos pos, BlockState state) {
        super(BBQBlocks.GRILL_ENTITY, pos, state);
    }

    @Override
    public int slots() {
        return places.length;
    }

    @Override
    public AABB area() {
        return AREA;
    }

    public ItemStack item(int slot) {
        return places[slot].item;
    }

    public boolean canFlip(int slot) {
        return places[slot].canFlip();
    }

    public boolean isFlipped(int slot) {
        return places[slot].flipped;
    }

    public boolean isHeated() {
        return getBlockState().getValue(GrillBlock.HAS_CAMPFIRE) || level != null && isHeated(level, worldPosition);
    }

    public boolean isGrilling() {
        return (!places[0].item.isEmpty() || !places[1].item.isEmpty()) && isHeated();
    }

    public boolean put(ServerLevel level, int slot, ItemStack held, Player player) {
        var recipe = level.recipeAccess().getRecipeFor(BBQRecipes.GRILLING, new SingleRecipeInput(held), level);
        if (recipe.isEmpty()) return false;
        places[slot] = new Place(held.consumeAndReturn(1, player), 0, recipe.get().value().time(), false, false);
        level.playSound(null, worldPosition, SoundEvents.LANTERN.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 0.7F, 1.0F);
        changed();
        return true;
    }

    public ItemStack take(int slot) {
        ItemStack taken = places[slot].item;
        places[slot] = Place.empty();
        changed();
        return taken;
    }

    public void flip(int slot) {
        Place place = places[slot];
        if (level == null || !place.canFlip()) return;
        place.flipped = true;
        place.time = place.duration / 2;
        level.playSound(null, worldPosition, ModSounds.BLOCK_SKILLET_ADD_FOOD.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
        changed();
    }

    /** What to tell someone looking at a skewer, or null where there is none. */
    public @Nullable Component status(int slot) {
        Place place = places[slot];
        if (place.item.isEmpty()) return null;
        if (place.burnt) return Component.translatable("barbequesdelight.status.burnt");
        if (place.canFlip()) return Component.translatable("barbequesdelight.info.flip");
        if (place.done()) return Component.translatable("barbequesdelight.status.cooked");
        if (!isHeated()) return Component.translatable("barbequesdelight.status.cold");
        int left = (place.flipped ? place.duration : place.duration / 2) - place.time;
        return Component.translatable("barbequesdelight.status.cook", (left + 19) / 20);
    }

    void tick(Level level) {
        boolean heated = isHeated();
        for (Place place : places) {
            if (place.item.isEmpty() || place.burnt) continue;
            if (!heated) {
                if (!place.done()) place.time = Math.max(place.flipped ? place.duration / 2 : 0, place.time - 2);
                continue;
            }
            place.time++;
            // Results come from the server; the client only counts along.
            if (level instanceof ServerLevel server) cook(server, place);
        }
        if (heated && level.isClientSide()) particles(level);
    }

    private void cook(ServerLevel level, Place place) {
        if (place.time >= place.duration * 2) {
            place.burnt = true;
            place.item = new ItemStack(BBQItems.BURNT_SKEWER);
            changed();
        } else if (place.flipped && place.time == place.duration) {
            var input = new SingleRecipeInput(place.item);
            level.recipeAccess().getRecipeFor(BBQRecipes.GRILLING, input, level).ifPresent(recipe -> {
                Seasoning seasoning = place.item.get(BBQItems.SEASONING);
                place.item = recipe.value().assemble(input);
                if (seasoning != null) seasoning.season(place.item);
                changed();
            });
        }
    }

    private void particles(Level level) {
        RandomSource random = level.getRandom();
        Direction side = getBlockState().getValue(GrillBlock.FACING).getClockWise();
        for (int slot = 0; slot < places.length; slot++) {
            if (places[slot].item.isEmpty()) continue;
            // slot 0 is on the left of whoever faces the front
            double x = worldPosition.getX() + 0.5 + side.getStepX() * -offset(slot);
            double z = worldPosition.getZ() + 0.5 + side.getStepZ() * -offset(slot);
            double y = worldPosition.getY() + 1.0;
            if (random.nextFloat() < 0.1F) level.addParticle(ModParticleTypes.STEAM.get(), x, y, z, 0, 0.01, 0);
            for (int i = 0; i < (places[slot].smoking() ? 8 : 1); i++) {
                if (random.nextFloat() < 0.2F) {
                    level.addParticle(ParticleTypes.SMOKE, x + (random.nextDouble() - 0.5) * 0.2, y, z + (random.nextDouble() - 0.5) * 0.2, 0, 5.0E-4, 0);
                }
            }
        }
    }

    void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level == null) return;
        for (Place place : places) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), place.item);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        List<Place> loaded = input.read("Skewers", Place.CODEC.listOf()).orElse(List.of());
        for (int i = 0; i < places.length; i++) places[i] = i < loaded.size() ? loaded.get(i) : Place.empty();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Skewers", Place.CODEC.listOf(), List.of(places));
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }
}
