package com.mao.barbequesdelight.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

/** The items lying on a block, ready to be drawn. */
class ItemsRenderState extends BlockEntityRenderState {
    record Entry(ItemStackRenderState model, float offset, int copies, long seed, boolean flipped) {
    }

    float angle;
    final List<Entry> entries = new ArrayList<>();

    void reset(BlockEntity block) {
        entries.clear();
        Direction direction = block.getBlockState().getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        angle = -direction.toYRot();
        // Light from above: the block itself is dark inside.
        if (block.getLevel() != null) lightCoords = LightCoordsUtil.getLightCoords(block.getLevel(), block.getBlockPos().above());
    }

    void add(ItemModelResolver models, BlockEntity block, ItemStack stack, int slot, float offset, int copies, boolean flipped) {
        if (stack.isEmpty()) return;
        ItemStackRenderState model = new ItemStackRenderState();
        models.updateForTopItem(model, stack, ItemDisplayContext.FIXED, block.getLevel(), null, (int) block.getBlockPos().asLong() + slot);
        entries.add(new Entry(model, offset, copies, stack.getItem().getDescriptionId().hashCode() + slot * 64L, flipped));
    }
}
