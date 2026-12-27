package com.mao.barbequesdelight.item;

import com.mao.barbequesdelight.block.GrillBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Set on a burning campfire, the grill takes the fire in under itself. */
public class GrillItem extends BlockItem {
    public GrillItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        boolean burning = state.is(Blocks.CAMPFIRE) && state.getValue(BlockStateProperties.LIT)
                && !state.getValue(BlockStateProperties.WATERLOGGED);
        if (!burning || context.getPlayer() != null && !context.getPlayer().mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())) {
            return super.useOn(context);
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, getBlock().defaultBlockState()
                    .setValue(GrillBlock.FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(GrillBlock.HAS_CAMPFIRE, true));
            level.playSound(null, pos, SoundEvents.LANTERN.placeSound().orElseThrow().value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }
}
