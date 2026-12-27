package com.mao.barbequesdelight.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Slots laid out side by side, picked by where the block is clicked. */
public interface Slots {
    int slots();

    /** The part of the block that holds the items, in block coordinates. */
    AABB area();

    /** Sideways distance of a slot from the middle, as the renderer turns the block. */
    default float offset(int slot) {
        return -((slot + 0.5F) / slots() - 0.5F) * 0.8F;
    }

    default int slotAt(BlockState state, BlockHitResult hit) {
        Vec3 at = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
        if (!area().inflate(0.02).contains(at)) return -1;
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING).getOpposite();
        double along = switch (facing) {
            case NORTH -> at.x;
            case SOUTH -> 1 - at.x;
            case EAST -> at.z;
            default -> 1 - at.z;
        };
        int slot = (int) (along * slots());
        return slot >= 0 && slot < slots() ? slot : -1;
    }
}
