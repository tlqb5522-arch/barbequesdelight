package com.mao.barbequesdelight.block;

import com.mao.barbequesdelight.BBQBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TrayBlockEntity extends StorageBlockEntity {
    public TrayBlockEntity(BlockPos pos, BlockState state) {
        super(BBQBlocks.TRAY_ENTITY, pos, state);
    }

    @Override
    public int slots() {
        return 3;
    }

    @Override
    public AABB area() {
        return TrayBlock.OUTER.bounds();
    }
}
