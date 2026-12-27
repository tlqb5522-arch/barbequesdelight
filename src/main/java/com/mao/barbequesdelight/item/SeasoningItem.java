package com.mao.barbequesdelight.item;

import com.mao.barbequesdelight.BBQItems;
import com.mao.barbequesdelight.Seasoning;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class SeasoningItem extends Item {
    private final Seasoning seasoning;

    public SeasoningItem(Properties properties, Seasoning seasoning) {
        super(properties);
        this.seasoning = seasoning;
    }

    public static boolean canSeason(ItemStack skewer) {
        return skewer.getItem() instanceof SkewerItem && !skewer.has(BBQItems.SEASONING);
    }

    /** Seasons the skewer in place; the holder of the stack has to tell its clients. */
    public void sprinkle(ItemStack self, ServerLevel level, Vec3 at, ItemStack skewer, Player player, InteractionHand hand) {
        seasoning.season(skewer);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SAND.breakSound().orElseThrow().value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(new DustParticleOptions(seasoning.color, 1.0F), at.x, at.y + 0.1, at.z, 8, 0.12, 0.05, 0.12, 0.0);
        self.hurtAndBreak(1, player, hand);
    }

    /** Sprinkles a skewer lying on any cutting board, Chopper's Delight's decorated one included. */
    public static InteractionResult useOnCuttingBoard(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isSpectator() || !(held.getItem() instanceof SeasoningItem seasoning)) return InteractionResult.PASS;
        BlockEntity board = level.getBlockEntity(hit.getBlockPos());
        if (board == null || !BuiltInRegistries.BLOCK.getKey(board.getBlockState().getBlock()).getPath().contains("cutting_board")) {
            return InteractionResult.PASS;
        }
        ItemStack skewer = storedItem(board);
        if (!canSeason(skewer)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            seasoning.sprinkle(held, server, hit.getLocation(), skewer, player, hand);
            board.setChanged();
            level.sendBlockUpdated(board.getBlockPos(), board.getBlockState(), board.getBlockState(), 3);
        }
        return InteractionResult.SUCCESS;
    }

    private static ItemStack storedItem(BlockEntity board) {
        try {
            return board.getClass().getMethod("getStoredItem").invoke(board) instanceof ItemStack stack ? stack : ItemStack.EMPTY;
        } catch (ReflectiveOperationException e) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(seasoning.info());
        super.appendHoverText(stack, context, display, lines, flag);
    }
}
